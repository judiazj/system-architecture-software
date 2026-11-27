package co.edu.unal.cartas.mesa.api;

import java.util.UUID;

/** Puerto de admisión de jugadores a un asiento tras congelar entrada + colchón (CU-06, G1, RD-40). */
public interface ISeatAdmission {

    boolean admitir(UUID idPartida, String codigoTipoMesa, int posicion, UUID idJugador);

    boolean admitir(UUID idPartida, String codigoTipoMesa, int posicion, UUID idJugador, String alias);
}
