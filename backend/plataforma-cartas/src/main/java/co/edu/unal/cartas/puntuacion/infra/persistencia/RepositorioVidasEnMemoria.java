package co.edu.unal.cartas.puntuacion.infra.persistencia;

import co.edu.unal.cartas.puntuacion.dominio.RepositorioVidas;
import co.edu.unal.cartas.puntuacion.dominio.Vida;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Almacén en memoria de vidas y acumulados materializados (ADR-10). */
@Repository
public class RepositorioVidasEnMemoria implements RepositorioVidas {

    private final Map<UUID, Map<Integer, Vida>> vidasPorPartida = new ConcurrentHashMap<>();

    @Override
    public void guardar(UUID idPartida, Vida vida) {
        vidasPorPartida.computeIfAbsent(idPartida, k -> new ConcurrentHashMap<>())
                .put(vida.posicion(), vida);
    }

    @Override
    public Optional<Vida> ultimaVida(UUID idPartida, int posicion) {
        Map<Integer, Vida> porPosicion = vidasPorPartida.get(idPartida);
        return porPosicion == null ? Optional.empty() : Optional.ofNullable(porPosicion.get(posicion));
    }

    @Override
    public List<Vida> ultimasVidasPorAsiento(UUID idPartida) {
        Map<Integer, Vida> porPosicion = vidasPorPartida.get(idPartida);
        return porPosicion == null ? List.of() : new ArrayList<>(porPosicion.values());
    }
}
