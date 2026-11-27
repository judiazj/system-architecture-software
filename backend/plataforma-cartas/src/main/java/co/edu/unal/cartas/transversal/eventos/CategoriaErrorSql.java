package co.edu.unal.cartas.transversal.eventos;

/** Categorías de error para la política de reintentos acotados y DLQ del outbox (ADR-09). */
public enum CategoriaErrorSql {
    /** Violación UNIQUE sobre clave de idempotencia (23505): se trata como éxito sin reintento. */
    DUPLICADO_IDEMPOTENTE,
    /** Fallos transitorios (40001, 40P01, 55P03, 08xxx): admiten hasta 5 reintentos exponenciales. */
    TRANSITORIO,
    /** Errores deterministas (otros 23xxx, 22xxx, deserialización): pasan directo a DLQ. */
    NO_TRANSITORIO
}
