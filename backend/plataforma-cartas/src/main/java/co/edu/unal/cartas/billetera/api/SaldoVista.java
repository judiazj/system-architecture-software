package co.edu.unal.cartas.billetera.api;

import java.math.BigDecimal;

/** Vista derivada de saldos del jugador a partir del libro de doble partida (RD-43, ADR-04). */
public record SaldoVista(BigDecimal disponible, BigDecimal congelado) {
}
