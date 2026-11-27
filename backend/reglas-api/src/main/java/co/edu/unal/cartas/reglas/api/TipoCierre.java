package co.edu.unal.cartas.reglas.api;

/** Tipos de cierre con sus tokens y ajuste de puntos (RD-21, RD-33). */
public enum TipoCierre {
    TOQUE(0, 0),
    PERFECTO(2, -10),
    EMPINTADO(3, -25);

    private final int tokens;
    private final int ajustePuntos;

    TipoCierre(int tokens, int ajustePuntos) {
        this.tokens = tokens;
        this.ajustePuntos = ajustePuntos;
    }

    public int tokens() {
        return tokens;
    }

    public int ajustePuntos() {
        return ajustePuntos;
    }
}
