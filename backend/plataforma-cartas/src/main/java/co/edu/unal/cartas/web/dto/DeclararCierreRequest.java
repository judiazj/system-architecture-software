package co.edu.unal.cartas.web.dto;

import co.edu.unal.cartas.reglas.api.CartaCodigo;
import co.edu.unal.cartas.reglas.api.DeclaracionCierre;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "Declaración de cierre de ronda (RD-19, CU-01, CU-02)")
public record DeclararCierreRequest(
        @Min(1) @Max(6) @Schema(example = "1") int posicion,
        @Min(1) @Schema(example = "5") long versionTurno,
        @NotEmpty @Valid List<AgrupacionDto> agrupaciones,
        @NotNull @Schema(example = "[]") List<String> sueltas,
        @NotBlank @Schema(example = "NUEVE-PICA-1") String descarte,
        @Schema(example = "false", description = "Indica si el jugador decide usar la gemela del Retrato como comodín (RD-07)")
        boolean gemelaComoComodin
) {

    public DeclaracionCierre aDominio() {
        return new DeclaracionCierre(
                agrupaciones.stream().map(AgrupacionDto::aDominio).toList(),
                sueltas.stream().map(CartaCodigo::desdeCodigo).toList(),
                CartaCodigo.desdeCodigo(descarte),
                gemelaComoComodin);
    }
}
