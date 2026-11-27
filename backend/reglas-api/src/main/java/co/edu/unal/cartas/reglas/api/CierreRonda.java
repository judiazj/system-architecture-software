package co.edu.unal.cartas.reglas.api;

import java.util.List;
import java.util.Objects;

/** Datos del cierre que el plug-in necesita para puntuar la ronda (RD-33). */
public record CierreRonda(
        int posicionGanador,
        TipoCierre tipoCierre,
        int sobrante,
        List<ManoFinal> perdedores
) {

    public CierreRonda {
        Objects.requireNonNull(tipoCierre, "El tipo de cierre es obligatorio");
        Objects.requireNonNull(perdedores, "La lista de perdedores es obligatoria");
        perdedores = List.copyOf(perdedores);
    }
}
