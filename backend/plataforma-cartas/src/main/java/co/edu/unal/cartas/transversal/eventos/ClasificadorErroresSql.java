package co.edu.unal.cartas.transversal.eventos;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Set;

/**
 * Clasificador de SQLSTATE y política de reintento exponencial del outbox (ADR-09).
 * Evita ciclos de reintento infinito cuando un duplicado choca con UNIQUE o llega un evento envenenado.
 */
@Component
public final class ClasificadorErroresSql {

    public static final int MAX_REINTENTOS = 5;
    private static final Set<String> SQLSTATES_TRANSITORIOS = Set.of("40001", "40P01", "55P03");

    public CategoriaErrorSql clasificar(String sqlState, boolean esClaveIdempotencia) {
        if (sqlState == null || sqlState.isBlank()) {
            return CategoriaErrorSql.NO_TRANSITORIO;
        }
        if ("23505".equals(sqlState) && esClaveIdempotencia) {
            return CategoriaErrorSql.DUPLICADO_IDEMPOTENTE;
        }
        if (SQLSTATES_TRANSITORIOS.contains(sqlState) || sqlState.startsWith("08")) {
            return CategoriaErrorSql.TRANSITORIO;
        }
        return CategoriaErrorSql.NO_TRANSITORIO;
    }

    /** Espera exponencial acotada: 1 s, 2 s, 4 s, 8 s, 16 s (ADR-09). */
    public Duration esperaParaIntento(int numeroIntento) {
        if (numeroIntento < 1 || numeroIntento > MAX_REINTENTOS) {
            throw new IllegalArgumentException("Número de intento fuera de rango (1.." + MAX_REINTENTOS + ")");
        }
        long segundos = 1L << (numeroIntento - 1);
        return Duration.ofSeconds(segundos);
    }

    public boolean debeEnviarADlq(CategoriaErrorSql categoria, int intentosRealizados) {
        if (categoria == CategoriaErrorSql.DUPLICADO_IDEMPOTENTE) {
            return false;
        }
        return categoria == CategoriaErrorSql.NO_TRANSITORIO || intentosRealizados >= MAX_REINTENTOS;
    }
}
