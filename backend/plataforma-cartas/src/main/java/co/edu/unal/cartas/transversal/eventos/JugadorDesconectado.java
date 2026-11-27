package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record JugadorDesconectado(UUID idPartida, int posicion, int timeoutsAcumulados) implements EventoDominio {
}
