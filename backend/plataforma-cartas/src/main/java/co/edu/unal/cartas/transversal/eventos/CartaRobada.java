package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record CartaRobada(UUID idPartida, int numeroRonda, int posicion, String origen) implements EventoDominio {
}
