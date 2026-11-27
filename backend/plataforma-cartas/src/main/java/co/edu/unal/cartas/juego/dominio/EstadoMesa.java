package co.edu.unal.cartas.juego.dominio;

import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.reglas.api.TipoCierre;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Estado caliente de la mesa mantenido por el nodo dueño (ADR-06).
 * Controla manos privadas, mazo, pozo de descarte, Retrato, versión de turno (connascence de tiempo)
 * y verificación de propiedad de cartas antes de evaluar declaraciones (deriva D3).
 */
public final class EstadoMesa {

    private final UUID idPartida;
    private final String modalidad;
    private final ParametrosRegla parametros;
    private final BigDecimal valorToken;
    private final CartaRegular retrato;
    private final String compromisoHash;
    private final int numeroRonda;
    private final List<Integer> ordenAsientos;
    private final Map<Integer, List<Carta>> manosPorPosicion;
    private final Map<Integer, Integer> timeoutsPorPosicion;
    private final Deque<Carta> mazo;
    private final Deque<Carta> pozoDescarte;
    private final Deque<Integer> colaUltimaOportunidad;

    private boolean retratoDisponibleParaJale;
    private int posicionEnTurno;
    private long versionTurno;
    private boolean haRobadoEnTurno;
    private Carta ultimaCartaRobada;
    private boolean roboObligatorioDelMazo;
    private FaseRonda fase;
    private Integer posicionGanador;
    private TipoCierre tipoCierre;
    private int sobranteGanador;

    public EstadoMesa(
            UUID idPartida,
            String modalidad,
            ParametrosRegla parametros,
            BigDecimal valorToken,
            CartaRegular retrato,
            String compromisoHash,
            int numeroRonda,
            List<Integer> ordenAsientos,
            int posicionInicial,
            Map<Integer, List<Carta>> manosPorPosicion,
            List<Carta> mazoInicial) {
        this.idPartida = idPartida;
        this.modalidad = modalidad;
        this.parametros = parametros;
        this.valorToken = valorToken;
        this.retrato = retrato;
        this.compromisoHash = compromisoHash;
        this.numeroRonda = numeroRonda;
        this.ordenAsientos = new ArrayList<>(ordenAsientos);
        this.manosPorPosicion = new TreeMap<>();
        manosPorPosicion.forEach((pos, cartas) -> this.manosPorPosicion.put(pos, new ArrayList<>(cartas)));
        this.timeoutsPorPosicion = new HashMap<>();
        ordenAsientos.forEach(pos -> this.timeoutsPorPosicion.put(pos, 0));
        this.mazo = new ArrayDeque<>(mazoInicial);
        this.pozoDescarte = new ArrayDeque<>();
        this.colaUltimaOportunidad = new ArrayDeque<>();
        this.retratoDisponibleParaJale = true;
        this.posicionEnTurno = posicionInicial;
        this.versionTurno = 1L;
        // RD-09 [SUP]: el jugador inicial recibe 11 cartas y en su primer turno solo descarta
        this.haRobadoEnTurno = true;
        this.roboObligatorioDelMazo = false;
        this.fase = FaseRonda.EN_JUEGO;
    }

    /** Connascence de tiempo controlada (CC-04): un comando de un turno vencido o ajeno se rechaza. */
    public boolean esTurnoVigente(int posicion, long version) {
        return fase != FaseRonda.CERRADA && posicion == posicionEnTurno && version == versionTurno;
    }

    /** Deriva D3 (ESC-06): comprueba que todas las cartas indicadas pertenecen a la mano del asiento. */
    public boolean manoContieneTodas(int posicion, List<Carta> cartas) {
        List<Carta> mano = manosPorPosicion.get(posicion);
        if (mano == null) {
            return false;
        }
        Set<String> codigosMano = mano.stream().map(Carta::codigo).collect(Collectors.toSet());
        return cartas.stream().allMatch(c -> codigosMano.contains(c.codigo()));
    }

    public Carta robarDelMazo() {
        Carta carta = mazo.pollFirst();
        if (carta == null) {
            throw new IllegalStateException("El mazo está vacío");
        }
        manosPorPosicion.get(posicionEnTurno).add(carta);
        haRobadoEnTurno = true;
        ultimaCartaRobada = carta;
        roboObligatorioDelMazo = false;
        return carta;
    }

    public Carta tomarUltimoDescarte() {
        Carta carta = pozoDescarte.pollFirst();
        if (carta == null) {
            throw new IllegalStateException("No hay carta disponible en el pozo de descarte");
        }
        manosPorPosicion.get(posicionEnTurno).add(carta);
        haRobadoEnTurno = true;
        ultimaCartaRobada = carta;
        return carta;
    }

    public void jalarRetrato() {
        manosPorPosicion.get(posicionEnTurno).add(retrato);
        retratoDisponibleParaJale = false;
        haRobadoEnTurno = true;
        ultimaCartaRobada = retrato;
        roboObligatorioDelMazo = false;
    }

    public Optional<Carta> descartarDeMano(int posicion, String codigoCarta) {
        List<Carta> mano = manosPorPosicion.get(posicion);
        if (mano == null) {
            return Optional.empty();
        }
        for (int i = 0; i < mano.size(); i++) {
            if (mano.get(i).codigo().equalsIgnoreCase(codigoCarta)) {
                Carta removida = mano.remove(i);
                pozoDescarte.addFirst(removida);
                return Optional.of(removida);
            }
        }
        return Optional.empty();
    }

    public void avanzarAlSiguienteTurno(boolean forzarRoboMazo) {
        int indiceActual = ordenAsientos.indexOf(posicionEnTurno);
        int siguienteIndice = (indiceActual + 1) % ordenAsientos.size();
        posicionEnTurno = ordenAsientos.get(siguienteIndice);
        versionTurno++;
        haRobadoEnTurno = false;
        ultimaCartaRobada = null;
        roboObligatorioDelMazo = forzarRoboMazo;
    }

    public int incrementarTimeout(int posicion) {
        int nuevo = timeoutsPorPosicion.getOrDefault(posicion, 0) + 1;
        timeoutsPorPosicion.put(posicion, nuevo);
        return nuevo;
    }

    public void removerAsiento(int posicion) {
        boolean eraSuTurno = posicion == posicionEnTurno;
        int indice = ordenAsientos.indexOf(posicion);
        if (indice < 0) {
            return;
        }
        ordenAsientos.remove(indice);
        manosPorPosicion.remove(posicion);
        if (eraSuTurno && !ordenAsientos.isEmpty()) {
            posicionEnTurno = ordenAsientos.get(indice % ordenAsientos.size());
            versionTurno++;
            haRobadoEnTurno = false;
            ultimaCartaRobada = null;
            roboObligatorioDelMazo = true;
        }
    }

    /** RD-14 [SUP]: extrae los descartes salvo el último para rebarajar y reponer el mazo. */
    public List<Carta> extraerDescartesParaRebarajar() {
        if (pozoDescarte.size() <= 1) {
            return List.of();
        }
        Carta ultimo = pozoDescarte.pollFirst();
        List<Carta> paraMezclar = new ArrayList<>(pozoDescarte);
        pozoDescarte.clear();
        pozoDescarte.addFirst(ultimo);
        return paraMezclar;
    }

    public void reponerMazo(List<Carta> cartasBarajadas) {
        mazo.addAll(cartasBarajadas);
    }

    public void abrirUltimaOportunidad(int ganador, TipoCierre tipo, int sobrante) {
        this.posicionGanador = ganador;
        this.tipoCierre = tipo;
        this.sobranteGanador = sobrante;
        this.fase = FaseRonda.ULTIMA_OPORTUNIDAD;
        colaUltimaOportunidad.clear();
        int idxGanador = ordenAsientos.indexOf(ganador);
        for (int i = 1; i < ordenAsientos.size(); i++) {
            colaUltimaOportunidad.addLast(ordenAsientos.get((idxGanador + i) % ordenAsientos.size()));
        }
        avanzarUltimaOportunidad();
    }

    public boolean avanzarUltimaOportunidad() {
        Integer siguiente = colaUltimaOportunidad.pollFirst();
        if (siguiente == null) {
            fase = FaseRonda.CERRADA;
            versionTurno++;
            return false;
        }
        posicionEnTurno = siguiente;
        versionTurno++;
        haRobadoEnTurno = false;
        ultimaCartaRobada = null;
        return true;
    }

    public void marcarCerrada(int ganador, TipoCierre tipo, int sobrante) {
        this.posicionGanador = ganador;
        this.tipoCierre = tipo;
        this.sobranteGanador = sobrante;
        this.fase = FaseRonda.CERRADA;
        this.versionTurno++;
    }

    public UUID idPartida() { return idPartida; }
    public String modalidad() { return modalidad; }
    public ParametrosRegla parametros() { return parametros; }
    public BigDecimal valorToken() { return valorToken; }
    public CartaRegular retrato() { return retrato; }
    public String compromisoHash() { return compromisoHash; }
    public int numeroRonda() { return numeroRonda; }
    public List<Integer> ordenAsientos() { return Collections.unmodifiableList(ordenAsientos); }
    public int posicionEnTurno() { return posicionEnTurno; }
    public long versionTurno() { return versionTurno; }
    public boolean haRobadoEnTurno() { return haRobadoEnTurno; }
    public Carta ultimaCartaRobada() { return ultimaCartaRobada; }
    public boolean roboObligatorioDelMazo() { return roboObligatorioDelMazo; }
    public boolean retratoDisponibleParaJale() { return retratoDisponibleParaJale; }
    public FaseRonda fase() { return fase; }
    public Integer posicionGanador() { return posicionGanador; }
    public TipoCierre tipoCierre() { return tipoCierre; }
    public int sobranteGanador() { return sobranteGanador; }
    public int cartasRestantesMazo() { return mazo.size(); }
    public Optional<Carta> cartaTopeDescarte() { return Optional.ofNullable(pozoDescarte.peekFirst()); }
    public List<Carta> manoDe(int posicion) {
        return List.copyOf(manosPorPosicion.getOrDefault(posicion, List.of()));
    }
    public Map<Integer, Integer> tamanoManos() {
        Map<Integer, Integer> tamanos = new TreeMap<>();
        manosPorPosicion.forEach((pos, mano) -> tamanos.put(pos, mano.size()));
        return tamanos;
    }
}
