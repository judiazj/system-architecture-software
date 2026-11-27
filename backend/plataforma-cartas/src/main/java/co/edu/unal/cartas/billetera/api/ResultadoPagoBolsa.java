package co.edu.unal.cartas.billetera.api;

import java.math.BigDecimal;

/** Desglose del pago de la bolsa final tras aplicar el rake del 5 % de la casa (RD-39). */
public record ResultadoPagoBolsa(BigDecimal bolsaTotal, BigDecimal premioNeto, BigDecimal rakeCasa) {
}
