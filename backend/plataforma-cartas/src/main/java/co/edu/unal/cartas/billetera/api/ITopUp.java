package co.edu.unal.cartas.billetera.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Puerto de recarga express en mesa: máximo 2 por partida en Apuntado (RF32, RD-42). */
public interface ITopUp {

    boolean recargarEnMesa(UUID idPartida, int posicion, UUID idJugador, BigDecimal montoUsd);

    int recargasUsadas(UUID idPartida, UUID idJugador);
}
