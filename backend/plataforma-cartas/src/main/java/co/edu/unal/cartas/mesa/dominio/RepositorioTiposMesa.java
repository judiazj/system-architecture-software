package co.edu.unal.cartas.mesa.dominio;

import java.util.List;
import java.util.Optional;

public interface RepositorioTiposMesa {

    Optional<TipoMesa> buscar(String codigo);

    List<TipoMesa> listarActivos();
}
