package co.edu.unal.cartas.billetera.dominio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Transacción contable inmutable de doble partida (ADR-04, CC-02, CC-03).
 * Invariante de dominio: la suma de todas las líneas debe ser exactamente cero (Σ = 0).
 */
public record TransaccionContable(String claveIdempotencia, String tipo, List<LineaContable> lineas) {

    public TransaccionContable {
        Objects.requireNonNull(claveIdempotencia, "La clave de idempotencia es obligatoria");
        Objects.requireNonNull(tipo, "El tipo de transacción es obligatorio");
        Objects.requireNonNull(lineas, "Las líneas contables son obligatorias");
        if (claveIdempotencia.isBlank()) {
            throw new IllegalArgumentException("La clave de idempotencia no puede estar vacía");
        }
        lineas = List.copyOf(lineas);
        BigDecimal suma = lineas.stream()
                .map(l -> l.monto().monto())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (suma.signum() != 0) {
            throw new IllegalArgumentException(
                    "Transacción contable desbalanceada (" + claveIdempotencia + "): suma = " + suma);
        }
    }
}
