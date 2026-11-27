package co.edu.unal.cartas.reglas.api;

/** Pintas con su jerarquía ♦ > ♥ > ♠ > ♣ (RD-03). */
public enum Palo {
    DIAMANTE(4, Color.ROJO),
    CORAZON(3, Color.ROJO),
    PICA(2, Color.NEGRO),
    TREBOL(1, Color.NEGRO);

    private final int jerarquia;
    private final Color color;

    Palo(int jerarquia, Color color) {
        this.jerarquia = jerarquia;
        this.color = color;
    }

    public int jerarquia() {
        return jerarquia;
    }

    public Color color() {
        return color;
    }
}
