package co.edu.unal.cartas.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Schema(description = "Identificación del asiento y versión de turno para comandos de juego (CC-04)")
public record TurnoRequest(
        @Min(1) @Max(6) @Schema(example = "1") int posicion,
        @Min(1) @Schema(example = "1", description = "Versión vigente del turno (control de connascence de tiempo)")
        long versionTurno
) {
}
