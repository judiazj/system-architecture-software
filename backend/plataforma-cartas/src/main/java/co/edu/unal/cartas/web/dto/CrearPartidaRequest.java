package co.edu.unal.cartas.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "Solicitud para crear una nueva sala a partir del catálogo de tipos de mesa (CU-05, RD-37)")
public record CrearPartidaRequest(
        @NotBlank @Schema(example = "NORMAL-BASICA", description = "Código del tipo de mesa del catálogo")
        String codigoTipoMesa,
        @NotNull @Schema(example = "11111111-1111-1111-1111-111111111111")
        UUID idAdministrador,
        @NotBlank @Size(max = 30) @Schema(example = "JulianDiaz")
        String aliasAdministrador
) {
}
