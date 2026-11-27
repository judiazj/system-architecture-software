package co.edu.unal.cartas.mesa.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Puerto de configuración de salas y consulta del catálogo de tipos de mesa (CU-05, RF01, RD-37). */
public interface ITableSetup {

    List<TipoMesaVista> listarTiposMesa();

    Optional<TipoMesaVista> buscarTipoMesa(String codigoTipoMesa);

    PartidaVista crearPartida(String codigoTipoMesa, UUID idAdministrador, String aliasAdministrador);

    Optional<PartidaVista> consultarPartida(UUID idPartida);

    PartidaVista marcarEnCurso(UUID idPartida);

    PartidaVista marcarFinalizada(UUID idPartida);
}
