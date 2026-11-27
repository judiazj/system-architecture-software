package co.edu.unal.cartas.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "Solicitud de admisión a un asiento congelando entrada + colchón (CU-06, G1, RD-40)")
public record UnirsePartidaRequest(
        @NotBlank @Schema(example = "NORMAL-BASICA") String codigoTipoMesa,
        @Min(1) @Max(6) @Schema(example = "1", description = "Posición del asiento (1 a 6)") int posicion,
        @NotNull @Schema(example = "22222222-2222-2222-2222-222222222222") UUID idJugador,
        @NotBlank @Size(max = 30) @Schema(example = "AlejandroC") String alias
) {
}
