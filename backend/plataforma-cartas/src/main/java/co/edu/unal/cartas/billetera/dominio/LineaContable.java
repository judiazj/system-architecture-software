package co.edu.unal.cartas.billetera.dominio;

import java.util.Objects;

/** Línea inmutable de un asiento de doble partida (+ débito / − crédito; ADR-04). */
public record LineaContable(String cuenta, Dinero monto) {

    public LineaContable {
        Objects.requireNonNull(cuenta, "La cuenta contable es obligatoria");
        Objects.requireNonNull(monto, "El monto de la línea es obligatorio");
        if (cuenta.isBlank()) {
            throw new IllegalArgumentException("La cuenta contable no puede estar vacía");
        }
        if (monto.monto().signum() == 0) {
            throw new IllegalArgumentException("Una línea contable no puede tener monto cero");
        }
    }
}
