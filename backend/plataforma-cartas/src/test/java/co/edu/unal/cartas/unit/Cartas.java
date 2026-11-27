package co.edu.unal.cartas.unit;

import co.edu.unal.cartas.reglas.api.Agrupacion;
import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.Joker;
import co.edu.unal.cartas.reglas.api.Palo;
import co.edu.unal.cartas.reglas.api.TipoAgrupacion;
import co.edu.unal.cartas.reglas.api.Valor;

import java.util.List;

/** Fábrica de cartas y agrupaciones de prueba para tests legibles (Clean Code). */
final class Cartas {

    private Cartas() {
    }

    static CartaRegular c(Valor v, Palo p) {
        return new CartaRegular(v, p, 1);
    }

    static CartaRegular c2(Valor v, Palo p) {
        return new CartaRegular(v, p, 2);
    }

    static Joker joker(int n) {
        return new Joker(n);
    }

    static Agrupacion grupo(Carta... cartas) {
        return new Agrupacion(TipoAgrupacion.MISMO_VALOR, List.of(cartas));
    }

    static Agrupacion escalera(Carta... cartas) {
        return new Agrupacion(TipoAgrupacion.ESCALERA, List.of(cartas));
    }
}
