package co.edu.unal.cartas.juego.aplicacion;

import co.edu.unal.cartas.juego.api.IDeck;
import co.edu.unal.cartas.juego.api.IPresence;
import co.edu.unal.cartas.juego.api.ITableCommands;
import co.edu.unal.cartas.juego.api.ITurnClock;
import co.edu.unal.cartas.juego.api.MazoPreparado;
import co.edu.unal.cartas.juego.api.ResultadoComando;
import co.edu.unal.cartas.juego.api.VistaPrivadaMesa;
import co.edu.unal.cartas.juego.dominio.EstadoMesa;
import co.edu.unal.cartas.juego.dominio.FaseRonda;
import co.edu.unal.cartas.juego.dominio.RepositorioEstadoMesa;
import co.edu.unal.cartas.mesa.api.AsientoVista;
import co.edu.unal.cartas.mesa.api.ISeatRevocation;
import co.edu.unal.cartas.mesa.api.ITableSetup;
import co.edu.unal.cartas.mesa.api.PartidaVista;
import co.edu.unal.cartas.puntuacion.api.IStanding;
import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaCodigo;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.CodigoCondicion;
import co.edu.unal.cartas.reglas.api.DeclaracionCierre;
import co.edu.unal.cartas.reglas.api.IClaimValidation;
import co.edu.unal.cartas.reglas.api.IConditionAward;
import co.edu.unal.cartas.reglas.api.IGameRuleResolver;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.reglas.api.ReglaJuego;
import co.edu.unal.cartas.reglas.api.ResultadoValidacion;
import co.edu.unal.cartas.reglas.api.TipoCierre;
import co.edu.unal.cartas.transversal.diario.IGameJournal;
import co.edu.unal.cartas.transversal.difusion.ITableBroadcast;
import co.edu.unal.cartas.transversal.eventos.CartaDescartada;
import co.edu.unal.cartas.transversal.eventos.CartaRobada;
import co.edu.unal.cartas.transversal.eventos.CondicionAdjudicada;
import co.edu.unal.cartas.transversal.eventos.IDomainEventPublisher;
import co.edu.unal.cartas.transversal.eventos.RetratoJalado;
import co.edu.unal.cartas.transversal.eventos.RondaIniciada;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * TurnOrchestratorComponent (CU-01, CU-02, CU-08..CU-22): coordina el flujo completo del turno.
 * Conoce la regla activa únicamente a través de {@link ReglaJuego} (reglas.api; GOV-04).
 */
@Service
public final class TurnOrchestrator implements ITableCommands {

    private static final int CARTAS_INICIALES = 10;
    private static final int CARTAS_PARA_JALE = 9;
    private static final int MAX_TIMEOUTS_EXPULSION = 2;

    private final RepositorioEstadoMesa estados;
    private final IDeck mazo;
    private final ITurnClock reloj;
    private final IPresence presencia;
    private final IGameRuleResolver reglas;
    private final IClaimValidation validadorCondiciones;
    private final IConditionAward adjudicaciones;
    private final ITableSetup mesas;
    private final ISeatRevocation revocacion;
    private final IStanding standing;
    private final FinalizadorRonda finalizador;
    private final IGameJournal diario;
    private final IDomainEventPublisher eventos;
    private final ITableBroadcast difusion;

    public TurnOrchestrator(
            RepositorioEstadoMesa estados,
            IDeck mazo,
            ITurnClock reloj,
            IPresence presencia,
            IGameRuleResolver reglas,
            IClaimValidation validadorCondiciones,
            IConditionAward adjudicaciones,
            ITableSetup mesas,
            ISeatRevocation revocacion,
            IStanding standing,
            FinalizadorRonda finalizador,
            IGameJournal diario,
            IDomainEventPublisher eventos,
            ITableBroadcast difusion) {
        this.estados = estados;
        this.mazo = mazo;
        this.reloj = reloj;
        this.presencia = presencia;
        this.reglas = reglas;
        this.validadorCondiciones = validadorCondiciones;
        this.adjudicaciones = adjudicaciones;
        this.mesas = mesas;
        this.revocacion = revocacion;
        this.standing = standing;
        this.finalizador = finalizador;
        this.diario = diario;
        this.eventos = eventos;
        this.difusion = difusion;
    }

    @Override
    public synchronized ResultadoComando iniciarRonda(UUID idPartida) {
        PartidaVista partida = mesas.consultarPartida(idPartida)
                .orElseThrow(() -> new IllegalArgumentException("Partida inexistente: " + idPartida));
        List<Integer> asientos = partida.asientos().stream()
                .filter(a -> "ACTIVO".equals(a.estado()))
                .map(AsientoVista::posicion)
                .sorted()
                .toList();
        if (asientos.size() < 2) {
            return ResultadoComando.rechazado("Se requieren al menos 2 jugadores activos para iniciar la ronda");
        }
        int numeroRonda = estados.buscar(idPartida).map(e -> e.numeroRonda() + 1).orElse(1);
        if (numeroRonda == 1) {
            mesas.marcarEnCurso(idPartida);
            if (partida.tipoMesa().limitePuntos() != null) {
                standing.inicializarVidas(idPartida, Set.copyOf(asientos));
            }
        }
        int inicial = determinarInicial(idPartida, numeroRonda, asientos);
        MazoPreparado preparado = mazo.prepararMazoBarajado();
        List<Carta> resto = new ArrayList<>(preparado.mazoRestante());
        Map<Integer, List<Carta>> manos = repartirManos(asientos, inicial, resto);
        ParametrosRegla params = new ParametrosRegla(
                partida.tipoMesa().umbralSobrante(), partida.tipoMesa().limitePuntos());
        EstadoMesa estado = new EstadoMesa(
                idPartida, partida.modalidad(), params, partida.tipoMesa().valorTokenUsd(),
                preparado.retrato(), preparado.compromisoHash(), numeroRonda, asientos, inicial, manos, resto);
        estados.guardar(estado);
        adjudicaciones.reiniciarRonda(idPartida, numeroRonda);
        reloj.iniciarTurno(idPartida, inicial, estado.versionTurno());
        RondaIniciada evento = new RondaIniciada(
                idPartida, numeroRonda, inicial, preparado.retrato().codigo(), preparado.compromisoHash());
        diario.registrar(evento);
        eventos.publicar(evento);
        difundirVistasPrivadas(estado);
        return ResultadoComando.ok(estado.versionTurno());
    }

    @Override
    public synchronized ResultadoComando robarDelMazo(UUID idPartida, int posicion, long versionTurno) {
        EstadoMesa mesa = validarTurno(idPartida, posicion, versionTurno, FaseRonda.EN_JUEGO);
        if (mesa == null) {
            return ResultadoComando.rechazado("Turno vencido, ajeno o fase inválida");
        }
        if (mesa.haRobadoEnTurno()) {
            return ResultadoComando.rechazado("Ya robaste una carta en este turno; ahora debes descartar o cerrar");
        }
        rebarajarSiMazoVacio(mesa);
        mesa.robarDelMazo();
        estados.guardar(mesa);
        registrarYPublicar(new CartaRobada(idPartida, mesa.numeroRonda(), posicion, "MAZO"));
        difundirVistasPrivadas(mesa);
        return ResultadoComando.ok(mesa.versionTurno());
    }

    @Override
    public synchronized ResultadoComando tomarDescarte(UUID idPartida, int posicion, long versionTurno) {
        EstadoMesa mesa = validarTurno(idPartida, posicion, versionTurno, FaseRonda.EN_JUEGO);
        if (mesa == null) {
            return ResultadoComando.rechazado("Turno vencido, ajeno o fase inválida");
        }
        if (mesa.haRobadoEnTurno()) {
            return ResultadoComando.rechazado("Ya robaste una carta en este turno");
        }
        if (mesa.roboObligatorioDelMazo()) {
            return ResultadoComando.rechazado(
                    "Por timeout o desconexión del turno anterior debes robar obligatoriamente del mazo (RD-11, RD-13)");
        }
        if (mesa.cartaTopeDescarte().isEmpty()) {
            return ResultadoComando.rechazado("No hay cartas en el pozo de descarte");
        }
        mesa.tomarUltimoDescarte();
        estados.guardar(mesa);
        registrarYPublicar(new CartaRobada(idPartida, mesa.numeroRonda(), posicion, "DESCARTE"));
        difundirVistasPrivadas(mesa);
        return ResultadoComando.ok(mesa.versionTurno());
    }

    @Override
    public synchronized ResultadoComando descartar(
            UUID idPartida, int posicion, long versionTurno, String codigoCarta) {
        EstadoMesa mesa = validarTurno(idPartida, posicion, versionTurno, FaseRonda.EN_JUEGO);
        if (mesa == null) {
            return ResultadoComando.rechazado("Turno vencido, ajeno o fase inválida");
        }
        if (!mesa.haRobadoEnTurno()) {
            return ResultadoComando.rechazado("Debes robar del mazo o tomar el descarte antes de descartar");
        }
        if (mesa.descartarDeMano(posicion, codigoCarta).isEmpty()) {
            return ResultadoComando.rechazado("La carta " + codigoCarta + " no se encuentra en tu mano");
        }
        registrarYPublicar(new CartaDescartada(idPartida, mesa.numeroRonda(), posicion, codigoCarta, false));
        mesa.avanzarAlSiguienteTurno(false);
        estados.guardar(mesa);
        reloj.iniciarTurno(idPartida, mesa.posicionEnTurno(), mesa.versionTurno());
        difundirVistasPrivadas(mesa);
        return ResultadoComando.ok(mesa.versionTurno());
    }

    @Override
    public synchronized ResultadoComando jalarRetrato(UUID idPartida, int posicion, long versionTurno) {
        EstadoMesa mesa = validarTurno(idPartida, posicion, versionTurno, FaseRonda.EN_JUEGO);
        if (mesa == null) {
            return ResultadoComando.rechazado("Turno vencido, ajeno o fase inválida");
        }
        if (mesa.haRobadoEnTurno() || !mesa.retratoDisponibleParaJale()) {
            return ResultadoComando.rechazado("El Retrato no está disponible para jale en este momento (RD-10)");
        }
        long cartasMismaPinta = mesa.manoDe(posicion).stream()
                .filter(CartaRegular.class::isInstance)
                .map(CartaRegular.class::cast)
                .filter(c -> c.palo() == mesa.retrato().palo())
                .count();
        if (cartasMismaPinta < CARTAS_PARA_JALE) {
            return ResultadoComando.rechazado("Necesitas 9 cartas de la pinta del Retrato para jalarlo (RD-10)");
        }
        mesa.jalarRetrato();
        estados.guardar(mesa);
        registrarYPublicar(new RetratoJalado(idPartida, mesa.numeroRonda(), posicion, mesa.retrato().codigo()));
        difundirVistasPrivadas(mesa);
        return ResultadoComando.ok(mesa.versionTurno());
    }

    @Override
    public synchronized ResultadoComando reclamarCondicion(
            UUID idPartida, int posicion, long versionTurno, CodigoCondicion condicion, List<String> codigosCartas) {
        EstadoMesa mesa = validarTurno(idPartida, posicion, versionTurno, FaseRonda.EN_JUEGO);
        if (mesa == null) {
            return ResultadoComando.rechazado("Solo puedes reclamar condiciones durante tu turno vigente");
        }
        List<Carta> mostradas = codigosCartas.stream().map(CartaCodigo::desdeCodigo).toList();
        if (!mesa.manoContieneTodas(posicion, mostradas)) {
            return ResultadoComando.rechazado("Las cartas mostradas deben pertenecer a tu mano");
        }
        if (!validadorCondiciones.esValido(condicion, mostradas, mesa.retrato())) {
            return ResultadoComando.rechazado("Las cartas mostradas no cumplen la condición " + condicion.name());
        }
        Set<CodigoCondicion> ganadas = adjudicaciones.adjudicar(idPartida, mesa.numeroRonda(), condicion, posicion);
        if (ganadas.isEmpty()) {
            return ResultadoComando.rechazado("La condición " + condicion.name() + " ya fue adjudicada en esta ronda");
        }
        ganadas.forEach(c -> registrarYPublicar(
                new CondicionAdjudicada(idPartida, mesa.numeroRonda(), posicion, c.name(), c.tokens())));
        difundirVistasPrivadas(mesa);
        return ResultadoComando.ok(mesa.versionTurno());
    }

    @Override
    public synchronized ResultadoComando declararCierre(
            UUID idPartida, int posicion, long versionTurno, DeclaracionCierre declaracion) {
        EstadoMesa mesa = validarTurno(idPartida, posicion, versionTurno, FaseRonda.EN_JUEGO);
        if (mesa == null) {
            return ResultadoComando.rechazado("Turno vencido o ajeno");
        }
        if (!mesa.haRobadoEnTurno()) {
            return ResultadoComando.rechazado("Debes tener 11 cartas en mano antes de declarar el cierre");
        }
        if (!mesa.manoContieneTodas(posicion, declaracion.todasLasCartas())) {
            return ResultadoComando.rechazado(
                    "Todas las cartas declaradas y el descarte deben pertenecer a tu mano actual");
        }
        ReglaJuego regla = reglas.resolver(mesa.modalidad(), mesa.parametros());
        ResultadoValidacion resultado = regla.validarCierre(declaracion, mesa.retrato());
        if (!resultado.valido()) {
            return ResultadoComando.rechazado(resultado.motivoRechazo());
        }
        mesa.descartarDeMano(posicion, declaracion.descarte().codigo());
        adjudicarTokensDeCierre(mesa, posicion, resultado.tipoCierre());
        completarOAbrirUltimaOportunidad(mesa, regla, posicion, resultado);
        return ResultadoComando.ok(mesa.versionTurno());
    }

    @Override
    public synchronized ResultadoComando ultimaOportunidad(
            UUID idPartida, int posicion, long versionTurno, boolean robarYReemplazar, String codigoCartaDescarte) {
        EstadoMesa mesa = validarTurno(idPartida, posicion, versionTurno, FaseRonda.ULTIMA_OPORTUNIDAD);
        if (mesa == null) {
            return ResultadoComando.rechazado("No corresponde tu turno de última oportunidad");
        }
        if (robarYReemplazar) {
            rebarajarSiMazoVacio(mesa);
            mesa.robarDelMazo();
            if (mesa.descartarDeMano(posicion, codigoCartaDescarte).isEmpty()) {
                return ResultadoComando.rechazado("Carta de reemplazo no encontrada en tu mano");
            }
        }
        boolean quedanRivales = mesa.avanzarUltimaOportunidad();
        estados.guardar(mesa);
        if (quedanRivales) {
            reloj.iniciarTurno(idPartida, mesa.posicionEnTurno(), mesa.versionTurno());
        } else {
            reloj.cancelar(idPartida);
            finalizador.ejecutarCierreCompleto(mesa);
        }
        difundirVistasPrivadas(mesa);
        return ResultadoComando.ok(mesa.versionTurno());
    }

    @Override
    public synchronized ResultadoComando procesarTimeout(UUID idPartida, int posicion, long versionTurno) {
        EstadoMesa mesa = validarTurno(idPartida, posicion, versionTurno, FaseRonda.EN_JUEGO);
        if (mesa == null) {
            return ResultadoComando.rechazado("Turno ya avanzado");
        }
        boolean forzarMazo = true;
        if (mesa.haRobadoEnTurno() && mesa.ultimaCartaRobada() != null) {
            String codigo = mesa.ultimaCartaRobada().codigo();
            mesa.descartarDeMano(posicion, codigo);
            registrarYPublicar(new CartaDescartada(idPartida, mesa.numeroRonda(), posicion, codigo, true));
            forzarMazo = false;
        }
        aplicarTimeoutYAvanzar(mesa, posicion, forzarMazo);
        return ResultadoComando.ok(mesa.versionTurno());
    }

    @Override
    public synchronized ResultadoComando procesarDesconexion(UUID idPartida, int posicion) {
        Optional<EstadoMesa> encontrada = estados.buscar(idPartida);
        if (encontrada.isEmpty()) {
            return ResultadoComando.rechazado("No existe ronda activa para la partida");
        }
        EstadoMesa mesa = encontrada.get();
        int timeouts = mesa.incrementarTimeout(posicion);
        presencia.marcarDesconectado(idPartida, posicion, timeouts);
        if (timeouts >= MAX_TIMEOUTS_EXPULSION) {
            mesa.removerAsiento(posicion);
            revocacion.expulsar(idPartida, posicion, "Dos timeouts acumulados por desconexión (RD-13)");
        } else if (mesa.posicionEnTurno() == posicion && mesa.fase() == FaseRonda.EN_JUEGO) {
            mesa.avanzarAlSiguienteTurno(true);
        }
        estados.guardar(mesa);
        difundirVistasPrivadas(mesa);
        return ResultadoComando.ok(mesa.versionTurno());
    }

    @Override
    public Optional<VistaPrivadaMesa> vistaPrivada(UUID idPartida, int posicion) {
        return estados.buscar(idPartida).map(mesa -> construirVistaPrivada(mesa, posicion));
    }

    private void completarOAbrirUltimaOportunidad(
            EstadoMesa mesa, ReglaJuego regla, int ganador, ResultadoValidacion resultado) {
        if (regla.permiteRecompra() && mesa.ordenAsientos().size() > 1) {
            mesa.abrirUltimaOportunidad(ganador, resultado.tipoCierre(), resultado.puntosSobrantes());
            estados.guardar(mesa);
            reloj.iniciarTurno(mesa.idPartida(), mesa.posicionEnTurno(), mesa.versionTurno());
        } else {
            mesa.marcarCerrada(ganador, resultado.tipoCierre(), resultado.puntosSobrantes());
            estados.guardar(mesa);
            reloj.cancelar(mesa.idPartida());
            finalizador.ejecutarCierreCompleto(mesa);
        }
        difundirVistasPrivadas(mesa);
    }

    private void aplicarTimeoutYAvanzar(EstadoMesa mesa, int posicion, boolean forzarMazo) {
        int timeouts = mesa.incrementarTimeout(posicion);
        if (timeouts >= MAX_TIMEOUTS_EXPULSION) {
            mesa.removerAsiento(posicion);
            revocacion.expulsar(mesa.idPartida(), posicion, "Dos timeouts acumulados (RD-12)");
        } else {
            mesa.avanzarAlSiguienteTurno(forzarMazo);
        }
        estados.guardar(mesa);
        reloj.iniciarTurno(mesa.idPartida(), mesa.posicionEnTurno(), mesa.versionTurno());
        difundirVistasPrivadas(mesa);
    }

    private void adjudicarTokensDeCierre(EstadoMesa mesa, int ganador, TipoCierre tipo) {
        if (tipo == TipoCierre.PERFECTO) {
            adjudicaciones.adjudicar(mesa.idPartida(), mesa.numeroRonda(), CodigoCondicion.CIERRE_PERFECTO, ganador);
        } else if (tipo == TipoCierre.EMPINTADO) {
            adjudicaciones.adjudicar(mesa.idPartida(), mesa.numeroRonda(), CodigoCondicion.CIERRE_EMPINTADO, ganador);
        }
    }

    private void rebarajarSiMazoVacio(EstadoMesa mesa) {
        if (mesa.cartasRestantesMazo() == 0) {
            List<Carta> descartes = mesa.extraerDescartesParaRebarajar();
            if (!descartes.isEmpty()) {
                mesa.reponerMazo(mazo.rebarajarDescartes(descartes));
            }
        }
    }

    private EstadoMesa validarTurno(UUID idPartida, int posicion, long versionTurno, FaseRonda faseEsperada) {
        Optional<EstadoMesa> encontrada = estados.buscar(idPartida);
        if (encontrada.isEmpty()) {
            return null;
        }
        EstadoMesa mesa = encontrada.get();
        return mesa.fase() == faseEsperada && mesa.esTurnoVigente(posicion, versionTurno) ? mesa : null;
    }

    private int determinarInicial(UUID idPartida, int numeroRonda, List<Integer> asientos) {
        if (numeroRonda == 1) {
            return mazo.sortearPosicionInicial(asientos);
        }
        int anterior = estados.buscar(idPartida).map(EstadoMesa::posicionEnTurno).orElse(asientos.getFirst());
        int idx = asientos.indexOf(anterior);
        return asientos.get((idx + 1) % asientos.size());
    }

    private Map<Integer, List<Carta>> repartirManos(
            List<Integer> asientos, int posicionInicial, List<Carta> mazoRestante) {
        Map<Integer, List<Carta>> manos = new LinkedHashMap<>();
        for (int pos : asientos) {
            int cantidad = pos == posicionInicial ? CARTAS_INICIALES + 1 : CARTAS_INICIALES;
            List<Carta> mano = new ArrayList<>(cantidad);
            for (int i = 0; i < cantidad; i++) {
                mano.add(mazoRestante.removeFirst());
            }
            manos.put(pos, mano);
        }
        return manos;
    }

    private void difundirVistasPrivadas(EstadoMesa mesa) {
        for (int posicion : mesa.ordenAsientos()) {
            VistaPrivadaMesa vista = construirVistaPrivada(mesa, posicion);
            difusion.enviarVista(mesa.idPartida(), posicion, vista.toString());
        }
    }

    private VistaPrivadaMesa construirVistaPrivada(EstadoMesa mesa, int posicion) {
        Map<String, Integer> condiciones = new LinkedHashMap<>();
        adjudicaciones.adjudicadasEnRonda(mesa.idPartida(), mesa.numeroRonda())
                .forEach((c, p) -> condiciones.put(c.name(), p));
        return new VistaPrivadaMesa(
                mesa.idPartida(),
                mesa.modalidad(),
                mesa.numeroRonda(),
                mesa.fase().name(),
                posicion,
                mesa.posicionEnTurno(),
                mesa.versionTurno(),
                mesa.haRobadoEnTurno(),
                mesa.roboObligatorioDelMazo(),
                mesa.retrato().codigo(),
                mesa.retratoDisponibleParaJale(),
                mesa.cartaTopeDescarte().map(Carta::codigo).orElse(null),
                mesa.cartasRestantesMazo(),
                mesa.compromisoHash(),
                mesa.manoDe(posicion).stream().map(Carta::codigo).toList(),
                mesa.tamanoManos(),
                condiciones,
                adjudicaciones.tokensPorPosicion(mesa.idPartida(), mesa.numeroRonda()));
    }

    private void registrarYPublicar(co.edu.unal.cartas.transversal.eventos.EventoDominio evento) {
        diario.registrar(evento);
        eventos.publicar(evento);
    }
}
