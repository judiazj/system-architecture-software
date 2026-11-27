package co.edu.unal.cartas.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Abono de dinero ficticio USD para pruebas y demostración del MVP (RD-05)")
public record AbonoFicticioRequest(
        @NotNull @Schema(example = "11111111-1111-1111-1111-111111111111") UUID idJugador,
        @NotNull @DecimalMin("0.01") @Schema(example = "100.00") BigDecimal montoUsd,
        @NotBlank @Schema(example = "fondeo-mvp-001") String claveIdempotencia
) {
}
