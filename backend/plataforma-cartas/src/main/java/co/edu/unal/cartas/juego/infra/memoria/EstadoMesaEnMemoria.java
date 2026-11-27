package co.edu.unal.cartas.juego.infra.memoria;

import co.edu.unal.cartas.juego.dominio.EstadoMesa;
import co.edu.unal.cartas.juego.dominio.RepositorioEstadoMesa;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Adaptador en memoria del estado caliente del nodo dueño (ADR-06; sustituible por Valkey 8). */
@Repository
public class EstadoMesaEnMemoria implements RepositorioEstadoMesa {

    private final Map<UUID, EstadoMesa> mesas = new ConcurrentHashMap<>();

    @Override
    public Optional<EstadoMesa> buscar(UUID idPartida) {
        return Optional.ofNullable(mesas.get(idPartida));
    }

    @Override
    public void guardar(EstadoMesa estado) {
        mesas.put(estado.idPartida(), estado);
    }
}
