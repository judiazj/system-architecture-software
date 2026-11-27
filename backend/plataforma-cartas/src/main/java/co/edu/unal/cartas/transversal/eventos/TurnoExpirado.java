package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record TurnoExpirado(UUID idPartida, int posicion, long versionTurno) implements EventoDominio {
}
