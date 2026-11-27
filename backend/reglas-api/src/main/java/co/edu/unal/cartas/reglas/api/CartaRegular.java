package co.edu.unal.cartas.reglas.api;

import java.util.Objects;

/** Carta con valor, pinta y número de copia; dos copias idénticas son gemelas (RD-01, RD-02). */
public record CartaRegular(Valor valor, Palo palo, int copia) implements Carta, Comparable<CartaRegular> {

    public CartaRegular {
        Objects.requireNonNull(valor, "El valor de la carta es obligatorio");
        Objects.requireNonNull(palo, "La pinta de la carta es obligatoria");
        if (copia < 1 || copia > 2) {
            throw new IllegalArgumentException("La copia de una carta regular debe ser 1 o 2");
        }
    }

    @Override
    public String codigo() {
        return valor.name() + "-" + palo.name() + "-" + copia;
    }

    @Override
    public int puntos() {
        return valor.puntos();
    }

    public boolean esGemelaDe(CartaRegular otra) {
        return otra != null && valor == otra.valor && palo == otra.palo && copia != otra.copia;
    }

    /** Jerarquía RD-03: primero prima el valor (A > … > 2), luego la pinta (♦ > ♥ > ♠ > ♣). */
    @Override
    public int compareTo(CartaRegular otra) {
        int porValor = Integer.compare(this.valor.ordinal(), otra.valor.ordinal());
        if (porValor != 0) {
            return porValor;
        }
        return Integer.compare(this.palo.jerarquia(), otra.palo.jerarquia());
    }
}
