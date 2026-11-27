package co.edu.unal.cartas.reglas.api;

/** Resultado neutral del evaluador del núcleo; cada plug-in decide con sus parámetros. */
public record EvaluacionDeclaracion(
        boolean agrupacionesValidas,
        int puntosSobrantes,
        boolean empintado,
        String motivo
) {
}
