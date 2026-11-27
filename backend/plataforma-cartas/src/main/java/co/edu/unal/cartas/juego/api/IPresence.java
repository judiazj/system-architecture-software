package co.edu.unal.cartas.juego.api;

import java.util.UUID;

/** Puerto de presencia de jugadores para gestionar desconexiones y reconexiones (RD-13, RF16). */
public interface IPresence {

    void marcarConectado(UUID idPartida, int posicion);

    void marcarDesconectado(UUID idPartida, int posicion, int timeoutsAcumulados);

    boolean estaConectado(UUID idPartida, int posicion);
}
