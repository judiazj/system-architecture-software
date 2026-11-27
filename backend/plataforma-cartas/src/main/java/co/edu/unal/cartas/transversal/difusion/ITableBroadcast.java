package co.edu.unal.cartas.transversal.difusion;

import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de difusión en tiempo real con vistas privadas por asiento (ADR-07, ESC-06, CC-05).
 * Nunca difunde cartas ajenas a un jugador.
 */
public interface ITableBroadcast {

    void enviarVista(UUID idPartida, int posicion, String vistaJson);

    void difundirEventoMesa(UUID idPartida, String eventoJson);

    Optional<String> ultimaVista(UUID idPartida, int posicion);
}
