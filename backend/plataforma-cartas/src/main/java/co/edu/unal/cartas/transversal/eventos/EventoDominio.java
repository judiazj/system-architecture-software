package co.edu.unal.cartas.transversal.eventos;

import java.util.UUID;

/**
 * Eventos de dominio con nombre fijo (connascence de nombre, ADR-05).
 * Usan tipos primitivos/JDK para no acoplar módulos entre sí (GOV-02).
 */
public sealed interface EventoDominio
        permits PartidaCreada, RondaIniciada, CartaRobada, CartaDescartada, RetratoJalado,
        TurnoExpirado, JugadorDesconectado, CondicionAdjudicada, RondaCerrada,
        PuntajeRondaCalculado, SolvenciaInsuficiente, RecompraRealizada, PartidaFinalizada {

    UUID idPartida();
}
