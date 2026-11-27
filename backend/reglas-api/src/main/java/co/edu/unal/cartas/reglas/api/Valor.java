package co.edu.unal.cartas.reglas.api;

/** Valores A > K > … > 2 (RD-03) y sus puntos (RD-04). El orden 0..12 soporta escaleras circulares (RD-17). */
public enum Valor {
    DOS(2),
    TRES(3),
    CUATRO(4),
    CINCO(5),
    SEIS(6),
    SIETE(7),
    OCHO(8),
    NUEVE(9),
    DIEZ(10),
    J(10),
    Q(10),
    K(10),
    AS(10);

    private final int puntos;

    Valor(int puntos) {
        this.puntos = puntos;
    }

    public int puntos() {
        return puntos;
    }

    /** Posición en el ciclo de 13 valores usado por la escalera circular (RD-17). */
    public int posicionCircular() {
        return ordinal();
    }
}
