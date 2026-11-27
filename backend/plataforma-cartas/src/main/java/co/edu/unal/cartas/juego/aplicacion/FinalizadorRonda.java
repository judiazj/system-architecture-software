package co.edu.unal.cartas.juego.aplicacion;

import co.edu.unal.cartas.billetera.api.IPotPayout;
import co.edu.unal.cartas.billetera.api.IRoundSettlement;
import co.edu.unal.cartas.billetera.api.SolicitudLiquidacion;
import co.edu.unal.cartas.juego.dominio.EstadoMesa;
import co.edu.unal.cartas.mesa.api.AsientoVista;
import co.edu.unal.cartas.mesa.api.ITableSetup;
import co.edu.unal.cartas.mesa.api.PartidaVista;
import co.edu.unal.cartas.puntuacion.api.IRoundScoring;
import co.edu.unal.cartas.puntuacion.api.IStanding;
import co.edu.unal.cartas.puntuacion.api.VidaClasificacionVista;
import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CierreRonda;
import co.edu.unal.cartas.reglas.api.IConditionAward;
import co.edu.unal.cartas.reglas.api.IGameRuleResolver;
import co.edu.unal.cartas.reglas.api.ManoFinal;
import co.edu.unal.cartas.reglas.api.ReglaJuego;
import co.edu.unal.cartas.transversal.diario.IGameJournal;
import co.edu.unal.cartas.transversal.eventos.IDomainEventPublisher;
import co.edu.unal.cartas.transversal.eventos.PartidaFinalizada;
import co.edu.unal.cartas.transversal.eventos.RondaCerrada;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Ejecuta los pasos 3 a 8 del cierre de ronda (RD-33..RD-39, CU-03):
 * liquidación diferencial por pares, puntuación del Apuntado, evaluación de fin de partida y pago de bolsa.
 */
@Component
final class FinalizadorRonda {

    private final IGameRuleResolver reglas;
    private final IConditionAward adjudicaciones;
    private final IRoundSettlement liquidacion;
    private final IRoundScoring puntuacion;
    private final IStanding standing;
    private final IPotPayout pagoBolsa;
    private final ITableSetup mesas;
    private final IGameJournal diario;
    private final IDomainEventPublisher eventos;

    FinalizadorRonda(
            IGameRuleResolver reglas,
            IConditionAward adjudicaciones,
            IRoundSettlement liquidacion,
            IRoundScoring puntuacion,
            IStanding standing,
            IPotPayout pagoBolsa,
            ITableSetup mesas,
            IGameJournal diario,
            IDomainEventPublisher eventos) {
        this.reglas = reglas;
        this.adjudicaciones = adjudicaciones;
        this.liquidacion = liquidacion;
        this.puntuacion = puntuacion;
        this.standing = standing;
        this.pagoBolsa = pagoBolsa;
        this.mesas = mesas;
        this.diario = diario;
        this.eventos = eventos;
    }

    void ejecutarCierreCompleto(EstadoMesa mesa) {
        RondaCerrada evento = new RondaCerrada(
                mesa.idPartida(), mesa.numeroRonda(), mesa.posicionGanador(),
                mesa.tipoCierre().name(), mesa.sobranteGanador());
        diario.registrar(evento);
        eventos.publicar(evento);

        liquidarCondiciones(mesa);
        ReglaJuego regla = reglas.resolver(mesa.modalidad(), mesa.parametros());
        int vivos = puntuarYContarVivos(mesa);
        if (regla.partidaTerminada(vivos)) {
            finalizarPartidaYPagarBolsa(mesa);
        }
    }

    private void liquidarCondiciones(EstadoMesa mesa) {
        Map<Integer, Integer> tokens = new HashMap<>();
        mesa.ordenAsientos().forEach(pos -> tokens.put(pos, 0));
        adjudicaciones.tokensPorPosicion(mesa.idPartida(), mesa.numeroRonda())
                .forEach((pos, t) -> tokens.merge(pos, t, Integer::sum));
        liquidacion.liquidarRonda(new SolicitudLiquidacion(
                mesa.idPartida(), mesa.numeroRonda(), tokens, mesa.valorToken()));
    }

    private int puntuarYContarVivos(EstadoMesa mesa) {
        List<ManoFinal> perdedores = new ArrayList<>();
        for (int pos : mesa.ordenAsientos()) {
            if (pos != mesa.posicionGanador()) {
                int puntos = mesa.manoDe(pos).stream().mapToInt(Carta::puntos).sum();
                perdedores.add(new ManoFinal(pos, puntos));
            }
        }
        CierreRonda cierre = new CierreRonda(
                mesa.posicionGanador(), mesa.tipoCierre(), mesa.sobranteGanador(), perdedores);
        puntuacion.puntuar(mesa.idPartida(), mesa.numeroRonda(), mesa.modalidad(), mesa.parametros(), cierre);
        if (mesa.parametros().limitePuntos() == null) {
            return 1;
        }
        List<VidaClasificacionVista> clasificacion =
                standing.clasificacion(mesa.idPartida(), mesa.parametros().limitePuntos());
        return (int) clasificacion.stream().filter(v -> !v.eliminado()).count();
    }

    private void finalizarPartidaYPagarBolsa(EstadoMesa mesa) {
        Optional<PartidaVista> partidaOpt = mesas.consultarPartida(mesa.idPartida());
        if (partidaOpt.isEmpty()) {
            return;
        }
        UUID idGanador = resolverIdGanador(partidaOpt.get(), mesa);
        if (idGanador != null) {
            pagoBolsa.pagarBolsa(mesa.idPartida(), idGanador);
        }
        mesas.marcarFinalizada(mesa.idPartida());
        PartidaFinalizada fin = new PartidaFinalizada(mesa.idPartida(), mesa.posicionGanador());
        diario.registrar(fin);
        eventos.publicar(fin);
    }

    private UUID resolverIdGanador(PartidaVista partida, EstadoMesa mesa) {
        int posicionGanadora = mesa.posicionGanador();
        if (mesa.parametros().limitePuntos() != null) {
            posicionGanadora = standing.clasificacion(mesa.idPartida(), mesa.parametros().limitePuntos()).stream()
                    .filter(v -> !v.eliminado())
                    .map(VidaClasificacionVista::posicion)
                    .findFirst()
                    .orElse(posicionGanadora);
        }
        int buscada = posicionGanadora;
        return partida.asientos().stream()
                .filter(a -> a.posicion() == buscada)
                .map(AsientoVista::idJugador)
                .findFirst()
                .orElse(null);
    }
}
