package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

public record RecompraRealizada(UUID idPartida, int posicion, int numeroVida, int puntajeHeredado)
        implements EventoDominio {
}
