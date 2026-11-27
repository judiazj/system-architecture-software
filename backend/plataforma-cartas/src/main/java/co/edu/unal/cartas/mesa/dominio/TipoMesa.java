package co.edu.unal.cartas.mesa.dominio;

import java.math.BigDecimal;

/** Catálogo de tipos de mesa (RD-37) y cálculo del colchón de garantía (RD-40). */
public record TipoMesa(
        String codigo,
        String modalidad,
        String nombre,
        BigDecimal entrada,
        BigDecimal valorToken,
        Integer limitePuntos,
        int umbralSobrante,
        int rondasColchon
) {

    public static final int TOKENS_MAXIMOS_RONDA = 20;

    /** RD-40: colchón = 20 tokens × valor del token × rondas (3 en Apuntado, 1 en Normal). */
    public BigDecimal colchon() {
        return valorToken
                .multiply(BigDecimal.valueOf(TOKENS_MAXIMOS_RONDA))
                .multiply(BigDecimal.valueOf(rondasColchon));
    }
}
