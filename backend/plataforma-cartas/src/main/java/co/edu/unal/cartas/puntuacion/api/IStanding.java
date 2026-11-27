package co.edu.unal.cartas.puntuacion.api;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Puerto de clasificación, eliminaciones y último en pie en el Apuntado 51/101 (RD-34, RD-36). */
public interface IStanding {

    void inicializarVidas(UUID idPartida, Set<Integer> posiciones);

    Set<Integer> eliminados(Map<Integer, Integer> acumuladoPorPosicion, int limitePuntos);

    int peorPuntajeVivo(Map<Integer, Integer> acumuladoPorPosicion, int limitePuntos);

    List<VidaClasificacionVista> clasificacion(UUID idPartida, int limitePuntos);
}
