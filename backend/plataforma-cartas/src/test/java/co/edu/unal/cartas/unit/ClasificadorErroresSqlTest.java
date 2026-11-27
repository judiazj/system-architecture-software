package co.edu.unal.cartas.unit;

import co.edu.unal.cartas.transversal.eventos.CategoriaErrorSql;
import co.edu.unal.cartas.transversal.eventos.ClasificadorErroresSql;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** ADR-09: pruebas unitarias del clasificador SQLSTATE, espera exponencial y criterio DLQ. */
class ClasificadorErroresSqlTest {

    private final ClasificadorErroresSql clasificador = new ClasificadorErroresSql();

    @Test
    void clasificaDuplicadoTransitorioYNoTransitorio() {
        assertEquals(CategoriaErrorSql.DUPLICADO_IDEMPOTENTE, clasificador.clasificar("23505", true));
        assertEquals(CategoriaErrorSql.NO_TRANSITORIO, clasificador.clasificar("23505", false));
        assertEquals(CategoriaErrorSql.TRANSITORIO, clasificador.clasificar("40001", false));
        assertEquals(CategoriaErrorSql.TRANSITORIO, clasificador.clasificar("40P01", false));
        assertEquals(CategoriaErrorSql.TRANSITORIO, clasificador.clasificar("55P03", false));
        assertEquals(CategoriaErrorSql.TRANSITORIO, clasificador.clasificar("08006", false));
        assertEquals(CategoriaErrorSql.NO_TRANSITORIO, clasificador.clasificar("23514", false));
        assertEquals(CategoriaErrorSql.NO_TRANSITORIO, clasificador.clasificar("22P02", false));
    }

    @Test
    void esperaExponencialYCriterioDlq() {
        assertEquals(Duration.ofSeconds(1), clasificador.esperaParaIntento(1));
        assertEquals(Duration.ofSeconds(2), clasificador.esperaParaIntento(2));
        assertEquals(Duration.ofSeconds(4), clasificador.esperaParaIntento(3));
        assertEquals(Duration.ofSeconds(8), clasificador.esperaParaIntento(4));
        assertEquals(Duration.ofSeconds(16), clasificador.esperaParaIntento(5));

        assertFalse(clasificador.debeEnviarADlq(CategoriaErrorSql.DUPLICADO_IDEMPOTENTE, 1));
        assertFalse(clasificador.debeEnviarADlq(CategoriaErrorSql.TRANSITORIO, 4));
        assertTrue(clasificador.debeEnviarADlq(CategoriaErrorSql.TRANSITORIO, 5));
        assertTrue(clasificador.debeEnviarADlq(CategoriaErrorSql.NO_TRANSITORIO, 1));
    }
}
