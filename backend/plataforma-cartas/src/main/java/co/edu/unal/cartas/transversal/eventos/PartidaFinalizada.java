package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record PartidaFinalizada(UUID idPartida, int posicionGanador) implements EventoDominio {
}
