package co.edu.unal.cartas.billetera.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Puerto de consulta y abono inicial de dinero ficticio del MVP (RF33, RD-05). */
public interface IConsultaSaldo {

    SaldoVista saldoDe(UUID idJugador);

    boolean acreditarSaldoFicticio(UUID idJugador, BigDecimal montoUsd, String claveIdempotencia);
}
