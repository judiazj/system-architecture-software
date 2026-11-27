package co.edu.unal.cartas.reglas.api;

import java.util.List;
import java.util.Objects;

/** Agrupación declarada por el jugador; el motor solo la valida (RD-19). */
public record Agrupacion(TipoAgrupacion tipo, List<Carta> cartas) {

    public Agrupacion {
        Objects.requireNonNull(tipo, "El tipo de agrupación es obligatorio");
        Objects.requireNonNull(cartas, "La lista de cartas es obligatoria");
        cartas = List.copyOf(cartas);
    }

    public int tamano() {
        return cartas.size();
    }
}
