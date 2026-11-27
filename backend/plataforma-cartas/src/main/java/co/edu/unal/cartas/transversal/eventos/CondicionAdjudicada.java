package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record CondicionAdjudicada(UUID idPartida, int numeroRonda, int posicion, String codigoCondicion, int tokens)
        implements EventoDominio {
}
