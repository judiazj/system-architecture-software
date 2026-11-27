package co.edu.unal.cartas.reglas.nucleo;

import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.Joker;

/** Decide si una carta actúa como comodín: Joker o gemela del Retrato elegida por el jugador (RD-07, RD-18). */
final class ClasificadorComodines {

    private final CartaRegular retrato;
    private final boolean gemelaComoComodin;

    ClasificadorComodines(CartaRegular retrato, boolean gemelaComoComodin) {
        this.retrato = retrato;
        this.gemelaComoComodin = gemelaComoComodin;
    }

    boolean esComodin(Carta carta) {
        if (carta instanceof Joker) {
            return true;
        }
        return gemelaComoComodin
                && retrato != null
                && carta instanceof CartaRegular regular
                && regular.esGemelaDe(retrato);
    }
}
