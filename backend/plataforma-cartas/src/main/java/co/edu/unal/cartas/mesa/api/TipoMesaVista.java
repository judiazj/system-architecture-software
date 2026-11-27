package co.edu.unal.cartas.mesa.api;

import java.math.BigDecimal;

/** Vista pública del catálogo de tipos de mesa (RD-37, RD-40). */
public record TipoMesaVista(
        String codigo,
        String modalidad,
        String nombre,
        BigDecimal entradaUsd,
        BigDecimal valorTokenUsd,
        Integer limitePuntos,
        int umbralSobrante,
        int rondasColchon,
        BigDecimal colchonUsd
) {
}
