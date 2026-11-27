package co.edu.unal.cartas.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Solicitud para descartar una carta física de la mano del jugador (RD-09)")
public record DescarteRequest(
        @Min(1) @Max(6) @Schema(example = "1") int posicion,
        @Min(1) @Schema(example = "1") long versionTurno,
        @NotBlank @Schema(example = "AS-PICA-1", description = "Código de carta: VALOR-PINTA-COPIA o JOKER-N")
        String codigoCarta
) {
}
