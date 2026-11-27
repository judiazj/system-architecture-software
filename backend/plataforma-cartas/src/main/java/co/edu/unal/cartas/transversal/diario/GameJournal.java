package co.edu.unal.cartas.transversal.diario;

import co.edu.unal.cartas.transversal.eventos.EventoDominio;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/** Diario de eventos de partida (append-only en memoria; listo para respaldo en auditoria.evento_partida). */
@Component
public final class GameJournal implements IGameJournal {

    private final List<EventoDominio> eventos = new CopyOnWriteArrayList<>();

    @Override
    public void registrar(EventoDominio evento) {
        eventos.add(evento);
    }

    @Override
    public List<EventoDominio> eventosDe(UUID idPartida) {
        return eventos.stream().filter(e -> e.idPartida().equals(idPartida)).toList();
    }
}
