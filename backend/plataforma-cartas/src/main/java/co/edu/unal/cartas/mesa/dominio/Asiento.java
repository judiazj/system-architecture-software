package co.edu.unal.cartas.mesa.dominio;

import java.util.UUID;

/** Asiento ocupado dentro de una partida (RD-05: posiciones 1 a 6). */
public record Asiento(int posicion, UUID idJugador, String alias, EstadoAsiento estado, int timeouts) {

    public Asiento {
        if (posicion < 1 || posicion > 6) {
            throw new IllegalArgumentException("La posición del asiento debe estar entre 1 y 6");
        }
        if (alias == null || alias.isBlank() || alias.length() > 30) {
            throw new IllegalArgumentException("El alias del jugador debe tener entre 1 y 30 caracteres");
        }
    }

    public Asiento conEstado(EstadoAsiento nuevoEstado) {
        return new Asiento(posicion, idJugador, alias, nuevoEstado, timeouts);
    }
}
