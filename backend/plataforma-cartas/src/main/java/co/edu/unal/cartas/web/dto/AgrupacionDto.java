package co.edu.unal.cartas.web.dto;

import co.edu.unal.cartas.reglas.api.Agrupacion;
import co.edu.unal.cartas.reglas.api.CartaCodigo;
import co.edu.unal.cartas.reglas.api.TipoAgrupacion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "Agrupación de cartas declarada por el jugador (mismo valor RD-16 o escalera circular RD-17)")
public record AgrupacionDto(
        @NotNull @Schema(example = "MISMO_VALOR") TipoAgrupacion tipo,
        @NotEmpty @Schema(example = "[\"SIETE-DIAMANTE-1\",\"SIETE-CORAZON-1\",\"SIETE-PICA-1\",\"SIETE-TREBOL-1\"]")
        List<String> cartas
) {

    public Agrupacion aDominio() {
        return new Agrupacion(tipo, cartas.stream().map(CartaCodigo::desdeCodigo).toList());
    }
}
