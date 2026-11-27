package co.edu.unal.cartas.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Schema(description = "Acción de última oportunidad de un rival tras un cierre en Apuntado (RD-22, CU-20)")
public record UltimaOportunidadRequest(
        @Min(1) @Max(6) @Schema(example = "2") int posicion,
        @Min(1) @Schema(example = "6") long versionTurno,
        @Schema(example = "true", description = "true para robar una carta del mazo y reemplazar una de la mano; false para pasar")
        boolean robarYReemplazar,
        @Schema(example = "K-TREBOL-1", nullable = true) String codigoCartaDescarte
) {
}
