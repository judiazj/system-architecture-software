package co.edu.unal.cartas.billetera.infra.persistencia;

import java.io.Serializable;
import java.util.Objects;

/** Llave compuesta de LineaContableEntity. */
public class LineaContableId implements Serializable {

    private Long transaccion;
    private Short numeroLinea;

    @Override
    public boolean equals(Object o) {
        return o instanceof LineaContableId otro && Objects.equals(transaccion, otro.transaccion) && Objects.equals(numeroLinea, otro.numeroLinea);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transaccion, numeroLinea);
    }
}
