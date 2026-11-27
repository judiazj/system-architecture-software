package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record RondaIniciada(UUID idPartida, int numeroRonda, int posicionInicial, String codigoRetrato,
                            String compromisoHash) implements EventoDominio {
}
