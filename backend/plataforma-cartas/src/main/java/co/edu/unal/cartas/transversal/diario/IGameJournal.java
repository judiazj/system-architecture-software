package co.edu.unal.cartas.transversal.diario;

import co.edu.unal.cartas.transversal.eventos.EventoDominio;

import java.util.List;
import java.util.UUID;

/** Puerto del diario inmutable de eventos de partida para auditoría y reconstrucción (RF35, ESC-05). */
public interface IGameJournal {

    void registrar(EventoDominio evento);

    List<EventoDominio> eventosDe(UUID idPartida);
}
