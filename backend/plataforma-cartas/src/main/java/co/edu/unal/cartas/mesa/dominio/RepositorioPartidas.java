package co.edu.unal.cartas.mesa.dominio;

import java.util.Optional;
import java.util.UUID;

public interface RepositorioPartidas {

    void guardar(Partida partida);

    Optional<Partida> buscar(UUID idPartida);
}
