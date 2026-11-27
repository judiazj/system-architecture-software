package co.edu.unal.cartas.reglas.api;

/**
 * Catálogo completo de condiciones alineado 1:1 con la migración V3__catalogos.sql (deriva D1, RD-29, RD-30).
 */
public enum CodigoCondicion {
    MAYOR(FaseCondicion.INICIAL, 1, false, null),
    MENOR(FaseCondicion.INICIAL, 1, false, null),
    PAR_MAYOR(FaseCondicion.INICIAL, 1, false, null),
    PAR_MENOR(FaseCondicion.INICIAL, 1, false, null),
    AS_DIAMANTE_UNO(FaseCondicion.INICIAL, 1, false, null),
    AS_DIAMANTE_DOS(FaseCondicion.INICIAL, 2, false, null),
    RETRATO(FaseCondicion.DESARROLLO, 1, false, null),
    TERNA_RUSA(FaseCondicion.DESARROLLO, 1, false, null),
    CUARTA_CRUZADA(FaseCondicion.DESARROLLO, 1, false, 5),
    CUARTA_RUSA_ROJA(FaseCondicion.DESARROLLO, 1, false, 4),
    CUARTA_RUSA_NEGRA(FaseCondicion.DESARROLLO, 1, false, 3),
    CUARTA_ESCALERA(FaseCondicion.DESARROLLO, 1, false, 2),
    CUARTA_NORMAL(FaseCondicion.DESARROLLO, 1, false, 1),
    QUINTA(FaseCondicion.DESARROLLO, 1, false, null),
    SEXTA(FaseCondicion.DESARROLLO, 1, false, null),
    SEPTIMA(FaseCondicion.DESARROLLO, 1, false, null),
    OCTAVA(FaseCondicion.DESARROLLO, 1, false, null),
    NOVENA(FaseCondicion.DESARROLLO, 1, true, null),
    DECIMA(FaseCondicion.DESARROLLO, 1, true, null),
    CIERRE_PERFECTO(FaseCondicion.CIERRE, 2, false, null),
    CIERRE_EMPINTADO(FaseCondicion.CIERRE, 3, false, null);

    private final FaseCondicion fase;
    private final int tokens;
    private final boolean admiteComodin;
    private final Integer nivelJerarquia;

    CodigoCondicion(FaseCondicion fase, int tokens, boolean admiteComodin, Integer nivelJerarquia) {
        this.fase = fase;
        this.tokens = tokens;
        this.admiteComodin = admiteComodin;
        this.nivelJerarquia = nivelJerarquia;
    }

    public FaseCondicion fase() {
        return fase;
    }

    public int tokens() {
        return tokens;
    }

    public boolean admiteComodin() {
        return admiteComodin;
    }

    /** Nivel jerárquico de cuartas (RD-30): Cruzada(5) > Rusa Roja(4) > Rusa Negra(3) > Escalera(2) > Normal(1). */
    public Integer nivelJerarquia() {
        return nivelJerarquia;
    }
}
