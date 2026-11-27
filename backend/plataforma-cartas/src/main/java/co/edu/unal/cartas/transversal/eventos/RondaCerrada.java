package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record RondaCerrada(UUID idPartida, int numeroRonda, int posicionGanador, String tipoCierre, int sobrante)
        implements EventoDominio {
}
