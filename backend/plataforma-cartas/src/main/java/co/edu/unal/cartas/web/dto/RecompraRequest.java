package co.edu.unal.cartas.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Solicitud de recompra de un jugador eliminado en Apuntado (RD-35, CU-24)")
public record RecompraRequest(
        @Min(1) @Max(6) @Schema(example = "3") int posicion,
        @NotNull UUID idJugador,
        @NotNull @DecimalMin("0.01") @Schema(example = "10.00") BigDecimal entradaMesa,
        @Schema(example = "101") int limitePuntos,
        @Min(1) @Schema(example = "3") int rondaActual
) {
}
