package co.edu.unal.cartas.reglas.api;

/** Comodín Joker del mazo (4 unidades físicas, 0 puntos si queda suelto; RD-02, RD-04). */
public record Joker(int numero) implements Carta {

    public Joker {
        if (numero < 1 || numero > 4) {
            throw new IllegalArgumentException("El número de Joker debe estar entre 1 y 4");
        }
    }

    @Override
    public String codigo() {
        return "JOKER-" + numero;
    }

    @Override
    public int puntos() {
        return 0;
    }
}
