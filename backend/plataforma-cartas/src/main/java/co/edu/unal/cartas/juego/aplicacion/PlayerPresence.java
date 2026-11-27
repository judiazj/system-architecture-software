package co.edu.unal.cartas.juego.aplicacion;

import co.edu.unal.cartas.juego.api.IPresence;
import co.edu.unal.cartas.transversal.eventos.IDomainEventPublisher;
import co.edu.unal.cartas.transversal.eventos.JugadorDesconectado;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** PlayerPresence (RD-13, RF16): rastrea la conectividad de cada asiento y emite {@link JugadorDesconectado}. */
@Service
public final class PlayerPresence implements IPresence {

    private final Map<String, Boolean> conectados = new ConcurrentHashMap<>();
    private final IDomainEventPublisher eventos;

    public PlayerPresence(IDomainEventPublisher eventos) {
        this.eventos = eventos;
    }

    @Override
    public void marcarConectado(UUID idPartida, int posicion) {
        conectados.put(clave(idPartida, posicion), true);
    }

    @Override
    public void marcarDesconectado(UUID idPartida, int posicion, int timeoutsAcumulados) {
        conectados.put(clave(idPartida, posicion), false);
        eventos.publicar(new JugadorDesconectado(idPartida, posicion, timeoutsAcumulados));
    }

    @Override
    public boolean estaConectado(UUID idPartida, int posicion) {
        return conectados.getOrDefault(clave(idPartida, posicion), true);
    }

    private static String clave(UUID idPartida, int posicion) {
        return idPartida + ":" + posicion;
    }
}
