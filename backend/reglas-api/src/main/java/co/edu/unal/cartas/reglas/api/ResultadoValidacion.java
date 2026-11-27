package co.edu.unal.cartas.reglas.api;

/** Respuesta del plug-in al orquestador; no expone el algoritmo de validación (Ley de Deméter). */
public record ResultadoValidacion(
        boolean valido,
        TipoCierre tipoCierre,
        int puntosSobrantes,
        String motivoRechazo
) {

    public static ResultadoValidacion aceptado(TipoCierre tipo, int sobrante) {
        return new ResultadoValidacion(true, tipo, sobrante, null);
    }

    public static ResultadoValidacion rechazado(String motivo) {
        return new ResultadoValidacion(false, null, -1, motivo);
    }
}
