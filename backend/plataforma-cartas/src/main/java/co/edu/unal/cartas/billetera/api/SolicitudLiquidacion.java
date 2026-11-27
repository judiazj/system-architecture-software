package co.edu.unal.cartas.billetera.api;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/** Datos de entrada para la liquidación diferencial de tokens por pares al cerrar una ronda (RD-38). */
public record SolicitudLiquidacion(
        UUID idPartida,
        int numeroRonda,
        Map<Integer, Integer> tokensPorPosicion,
        BigDecimal valorToken
) {

    public SolicitudLiquidacion {
        tokensPorPosicion = Map.copyOf(tokensPorPosicion);
    }
}
