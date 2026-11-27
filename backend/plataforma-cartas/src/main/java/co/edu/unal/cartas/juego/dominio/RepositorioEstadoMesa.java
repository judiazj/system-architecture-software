package co.edu.unal.cartas.juego.dominio;

import java.util.Optional;
import java.util.UUID;

/** Puerto secundario para el estado caliente de la mesa (memoria local / Valkey 8, ADR-06). */
public interface RepositorioEstadoMesa {

    Optional<EstadoMesa> buscar(UUID idPartida);

    void guardar(EstadoMesa estado);
}
