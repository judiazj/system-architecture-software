package co.edu.unal.cartas.puntuacion.api;

import co.edu.unal.cartas.reglas.api.CierreRonda;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;

import java.util.Map;
import java.util.UUID;

/** Puerto de cálculo y registro de puntos de ronda en Apuntado (RD-33, ADR-10). */
public interface IRoundScoring {

    Map<Integer, Integer> puntuar(
            UUID idPartida, int numeroRonda, String modalidad, ParametrosRegla parametros, CierreRonda cierre);
}
