package co.edu.unal.cartas.reglas.api;

/** Carta física de la baraja de 108 cartas (RD-02). */
public sealed interface Carta permits CartaRegular, Joker {

    String codigo();

    int puntos();
}
