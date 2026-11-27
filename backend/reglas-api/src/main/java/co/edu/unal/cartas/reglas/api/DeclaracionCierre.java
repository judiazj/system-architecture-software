package co.edu.unal.cartas.reglas.api;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Declaración de cierre (RD-19, planning v2): el jugador organiza sus agrupaciones, marca las
 * sueltas, elige el descarte y decide si usa la gemela del Retrato como comodín.
 */
public record DeclaracionCierre(
        List<Agrupacion> agrupaciones,
        List<Carta> sueltas,
        Carta descarte,
        boolean gemelaComoComodin
) {

    public DeclaracionCierre {
        Objects.requireNonNull(agrupaciones, "Las agrupaciones son obligatorias");
        Objects.requireNonNull(sueltas, "Las cartas sueltas son obligatorias");
        Objects.requireNonNull(descarte, "La carta de descarte es obligatoria");
        agrupaciones = List.copyOf(agrupaciones);
        sueltas = List.copyOf(sueltas);
    }

    /** Las 10 cartas que quedan en la mano tras descartar la número 11. */
    public List<Carta> cartasEnMano() {
        return Stream.concat(agrupaciones.stream().flatMap(a -> a.cartas().stream()), sueltas.stream()).toList();
    }

    /** Las 11 cartas totales involucradas en la declaración (10 en mano + 1 descarte). */
    public List<Carta> todasLasCartas() {
        return Stream.concat(cartasEnMano().stream(), Stream.of(descarte)).toList();
    }
}
