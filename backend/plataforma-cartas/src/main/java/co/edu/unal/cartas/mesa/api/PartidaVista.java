package co.edu.unal.cartas.mesa.api;

import java.util.List;
import java.util.UUID;

/** Vista pública de una partida y sus asientos (RF01, RF02, RF09). */
public record PartidaVista(
        UUID idPartida,
        String codigoTipoMesa,
        String modalidad,
        String estado,
        UUID idAdministrador,
        TipoMesaVista tipoMesa,
        List<AsientoVista> asientos
) {

    public PartidaVista {
        asientos = List.copyOf(asientos);
    }
}
