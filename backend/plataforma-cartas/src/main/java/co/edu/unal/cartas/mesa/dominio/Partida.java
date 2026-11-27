package co.edu.unal.cartas.mesa.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

/** Agregado raíz del módulo Mesa: controla asientos (2 a 6 jugadores; RD-05) y ciclo de vida de la sala. */
public final class Partida {

    public static final int MIN_JUGADORES = 2;
    public static final int MAX_JUGADORES = 6;

    private final UUID idPartida;
    private final TipoMesa tipoMesa;
    private final UUID idAdministrador;
    private final Map<Integer, Asiento> asientos = new TreeMap<>();
    private EstadoPartida estado;

    public Partida(UUID idPartida, TipoMesa tipoMesa, UUID idAdministrador) {
        this.idPartida = idPartida;
        this.tipoMesa = tipoMesa;
        this.idAdministrador = idAdministrador;
        this.estado = EstadoPartida.ABIERTA;
    }

    public synchronized void agregarAsiento(Asiento asiento) {
        if (estado != EstadoPartida.ABIERTA) {
            throw new IllegalStateException("No se pueden admitir jugadores: la partida no está abierta");
        }
        if (asientos.containsKey(asiento.posicion())) {
            throw new IllegalStateException("La posición " + asiento.posicion() + " ya está ocupada");
        }
        boolean yaSentado = asientos.values().stream()
                .anyMatch(a -> a.idJugador().equals(asiento.idJugador()));
        if (yaSentado) {
            throw new IllegalStateException("El jugador ya tiene un asiento en esta partida");
        }
        asientos.put(asiento.posicion(), asiento);
    }

    public synchronized void iniciar() {
        long activos = asientos.values().stream().filter(a -> a.estado() == EstadoAsiento.ACTIVO).count();
        if (activos < MIN_JUGADORES || activos > MAX_JUGADORES) {
            throw new IllegalStateException(
                    "Se requieren entre " + MIN_JUGADORES + " y " + MAX_JUGADORES + " jugadores activos para iniciar");
        }
        this.estado = EstadoPartida.EN_CURSO;
    }

    public synchronized void finalizar() {
        this.estado = EstadoPartida.FINALIZADA;
    }

    public synchronized Optional<Asiento> actualizarEstadoAsiento(int posicion, EstadoAsiento nuevoEstado) {
        Asiento actual = asientos.get(posicion);
        if (actual == null) {
            return Optional.empty();
        }
        Asiento actualizado = actual.conEstado(nuevoEstado);
        asientos.put(posicion, actualizado);
        return Optional.of(actualizado);
    }

    public UUID idPartida() { return idPartida; }
    public TipoMesa tipoMesa() { return tipoMesa; }
    public UUID idAdministrador() { return idAdministrador; }
    public synchronized EstadoPartida estado() { return estado; }
    public synchronized List<Asiento> asientos() { return new ArrayList<>(asientos.values()); }
    public synchronized Optional<Asiento> asientoEn(int posicion) { return Optional.ofNullable(asientos.get(posicion)); }
}
