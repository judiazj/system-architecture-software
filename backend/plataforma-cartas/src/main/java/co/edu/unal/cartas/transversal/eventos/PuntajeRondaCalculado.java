package co.edu.unal.cartas.transversal.eventos;

import java.util.Map;
import java.util.UUID;

public record PuntajeRondaCalculado(UUID idPartida, int numeroRonda, Map<Integer, Integer> puntosPorPosicion)
        implements EventoDominio {

    public PuntajeRondaCalculado {
        puntosPorPosicion = Map.copyOf(puntosPorPosicion);
    }
}
