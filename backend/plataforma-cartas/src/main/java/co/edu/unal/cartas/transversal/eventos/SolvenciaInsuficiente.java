package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record SolvenciaInsuficiente(UUID idPartida, int posicion, UUID idJugador) implements EventoDominio {
}
