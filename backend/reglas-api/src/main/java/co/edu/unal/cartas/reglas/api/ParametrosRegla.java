package co.edu.unal.cartas.reglas.api;

/**
 * Parámetros que el tipo de mesa entrega al plug-in (RD-37, ESC-02).
 * {@code limitePuntos} es nulo en Juego Normal y 51 o 101 en Apuntado.
 * {@code umbralSobrante} ∈ [0..5] (deriva D2 alineada con mesa.tipo_mesa): 5 aplica ≤ 5 (negocio)
 * y 4 reproduce el literal < 5 de la guía.
 */
public record ParametrosRegla(int umbralSobrante, Integer limitePuntos) {

    public static final int UMBRAL_MINIMO = 0;
    public static final int UMBRAL_MAXIMO = 5;

    public ParametrosRegla {
        if (umbralSobrante < UMBRAL_MINIMO || umbralSobrante > UMBRAL_MAXIMO) {
            throw new IllegalArgumentException(
                    "El umbral de sobrante debe estar entre " + UMBRAL_MINIMO + " y " + UMBRAL_MAXIMO);
        }
    }
}
