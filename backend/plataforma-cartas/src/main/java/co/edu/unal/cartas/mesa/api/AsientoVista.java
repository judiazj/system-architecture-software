package co.edu.unal.cartas.mesa.api;

import java.util.UUID;

/** Vista pública de un asiento ocupado en la mesa (RD-05). */
public record AsientoVista(
        int posicion,
        UUID idJugador,
        String alias,
        String estado,
        int timeouts
) {
}
