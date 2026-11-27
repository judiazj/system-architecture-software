package co.edu.unal.cartas.mesa.infra.persistencia;

import co.edu.unal.cartas.mesa.dominio.Partida;
import co.edu.unal.cartas.mesa.dominio.RepositorioPartidas;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Almacén concurrente de partidas activas en memoria para el MVP. */
@Repository
public class RepositorioPartidasEnMemoria implements RepositorioPartidas {

    private final Map<UUID, Partida> partidas = new ConcurrentHashMap<>();

    @Override
    public void guardar(Partida partida) {
        partidas.put(partida.idPartida(), partida);
    }

    @Override
    public Optional<Partida> buscar(UUID idPartida) {
        return Optional.ofNullable(partidas.get(idPartida));
    }
}
