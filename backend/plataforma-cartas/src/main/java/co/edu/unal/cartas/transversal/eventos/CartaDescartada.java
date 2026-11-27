package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record CartaDescartada(UUID idPartida, int numeroRonda, int posicion, String codigoCarta,
                              boolean automatico) implements EventoDominio {
}
