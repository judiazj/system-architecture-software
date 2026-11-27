package co.edu.unal.cartas.web.dto;

import co.edu.unal.cartas.reglas.api.CodigoCondicion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "Solicitud de reclamo de una condición inicial o de desarrollo (RD-24..RD-32)")
public record ReclamoCondicionRequest(
        @Min(1) @Max(6) @Schema(example = "1") int posicion,
        @Min(1) @Schema(example = "2") long versionTurno,
        @NotNull @Schema(example = "TERNA_RUSA") CodigoCondicion condicion,
        @NotEmpty @Schema(example = "[\"J-DIAMANTE-1\",\"J-DIAMANTE-2\",\"J-CORAZON-1\"]")
        List<String> codigosCartas
) {
}
