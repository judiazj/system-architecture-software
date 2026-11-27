package co.edu.unal.cartas.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "Evaluación sin efectos secundarios (dry-run) para habilitar «Tocar» o «Ganar» (RF20, RD-19)")
public record ValidarCierreDryRunRequest(
        @NotBlank @Schema(example = "NORMAL") String modalidad,
        @Min(0) @Max(5) @Schema(example = "5") int umbralSobrante,
        @Schema(example = "101", nullable = true, description = "Nulo en NORMAL; 51 o 101 en APUNTADO")
        Integer limitePuntos,
        @NotBlank @Schema(example = "Q-CORAZON-1") String codigoRetrato,
        @NotEmpty @Valid List<AgrupacionDto> agrupaciones,
        @NotNull @Schema(example = "[]") List<String> sueltas,
        @NotBlank @Schema(example = "NUEVE-PICA-1") String descarte,
        boolean gemelaComoComodin
) {
}
