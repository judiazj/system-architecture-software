package co.edu.unal.cartas.puntuacion.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Puerto de recompras en Apuntado: máx. 2, 50 % entrada, hereda peor puntaje vivo, requiere ≥ 2 vivos (RD-35). */
public interface IRebuy {

    ResultadoRecompra recomprar(
            UUID idPartida, int posicion, UUID idJugador, BigDecimal entradaMesa, int limitePuntos, int rondaActual);
}
