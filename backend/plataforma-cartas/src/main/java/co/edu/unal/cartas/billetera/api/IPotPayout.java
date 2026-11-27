package co.edu.unal.cartas.billetera.api;

import java.util.UUID;

/** Puerto de pago de bolsa al ganador descontando el rake del 5 % de la casa (RD-39). */
public interface IPotPayout {

    ResultadoPagoBolsa pagarBolsa(UUID idPartida, UUID idGanador);
}
