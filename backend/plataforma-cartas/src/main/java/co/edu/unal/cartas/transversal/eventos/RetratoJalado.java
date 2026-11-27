package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record RetratoJalado(UUID idPartida, int numeroRonda, int posicion, String codigoRetrato)
        implements EventoDominio {
}
