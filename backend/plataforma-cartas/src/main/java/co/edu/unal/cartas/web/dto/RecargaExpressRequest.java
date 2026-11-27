package co.edu.unal.cartas.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Recarga express de colchón en mesa (máx. 2 por partida en Apuntado; RD-42, RF32)")
public record RecargaExpressRequest(
        @NotNull UUID idPartida,
        @Min(1) @Max(6) @Schema(example = "1") int posicion,
        @NotNull UUID idJugador,
        @NotNull @DecimalMin("0.01") @Schema(example = "20.00") BigDecimal montoUsd
) {
}
