package co.edu.unal.cartas.puntuacion.dominio;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Puerto secundario de persistencia de vidas y acumulados materializados (ADR-10). */
public interface RepositorioVidas {

    void guardar(UUID idPartida, Vida vida);

    Optional<Vida> ultimaVida(UUID idPartida, int posicion);

    List<Vida> ultimasVidasPorAsiento(UUID idPartida);
}
