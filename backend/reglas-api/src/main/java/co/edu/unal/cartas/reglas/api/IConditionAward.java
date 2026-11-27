package co.edu.unal.cartas.reglas.api;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Puerto que garantiza la unicidad de adjudicación por condición y ronda (RD-24),
 * así como el apilamiento de Cuarta Cruzada sobre Cuarta Normal (RD-30).
 */
public interface IConditionAward {

    /**
     * Intenta adjudicar la condición al asiento indicado.
     * @return conjunto de condiciones efectivamente adjudicadas (incluye apilamiento si aplica); vacío si ya fue adjudicada.
     */
    Set<CodigoCondicion> adjudicar(UUID idPartida, int numeroRonda, CodigoCondicion condicion, int posicion);

    /** Devuelve los tokens acumulados por posición en la ronda (máximo 20 en total por RD-29). */
    Map<Integer, Integer> tokensPorPosicion(UUID idPartida, int numeroRonda);

    /** Devuelve el mapa de condiciones ya adjudicadas (condición → posición ganadora) para la ronda. */
    Map<CodigoCondicion, Integer> adjudicadasEnRonda(UUID idPartida, int numeroRonda);

    /** Limpia o inicializa el registro para una nueva ronda (RD-24). */
    void reiniciarRonda(UUID idPartida, int numeroRonda);
}
