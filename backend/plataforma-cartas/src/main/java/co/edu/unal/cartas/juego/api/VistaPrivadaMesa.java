package co.edu.unal.cartas.juego.api;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Vista estrictamente privada de un asiento en la mesa (ESC-06, CC-05, ADR-07).
 * Solo expone las cartas del asiento solicitante; de los rivales únicamente muestra su conteo.
 */
public record VistaPrivadaMesa(
        UUID idPartida,
        String modalidad,
        int numeroRonda,
        String fase,
        int posicionSolicitante,
        int posicionEnTurno,
        long versionTurno,
        boolean haRobadoEnTurno,
        boolean roboObligatorioDelMazo,
        String codigoRetrato,
        boolean retratoDisponibleParaJale,
        String cartaTopeDescarte,
        int cartasRestantesMazo,
        String compromisoHash,
        List<String> misCartas,
        Map<Integer, Integer> tamanoManoPorAsiento,
        Map<String, Integer> condicionesAdjudicadas,
        Map<Integer, Integer> tokensEnRonda
) {

    public VistaPrivadaMesa {
        misCartas = List.copyOf(misCartas);
        tamanoManoPorAsiento = Map.copyOf(tamanoManoPorAsiento);
        condicionesAdjudicadas = Map.copyOf(condicionesAdjudicadas);
        tokensEnRonda = Map.copyOf(tokensEnRonda);
    }
}
