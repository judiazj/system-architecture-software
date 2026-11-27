package co.edu.unal.cartas.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Respuesta estandarizada de error en español, accionable y sin detalles internos (CC-07)")
public record ErrorApi(
        @Schema(example = "400") int status,
        @Schema(example = "Solicitud inválida") String error,
        @Schema(example = "El sobrante (7 pts) supera el umbral permitido de 5 pts") String mensaje,
        @Schema(example = "/api/v1/mesas/11111111-1111-1111-1111-111111111111/juego/cierre") String ruta,
        Instant timestamp
) {
}
