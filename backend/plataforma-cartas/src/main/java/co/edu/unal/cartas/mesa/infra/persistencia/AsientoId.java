package co.edu.unal.cartas.mesa.infra.persistencia;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Llave compuesta de AsientoEntity. */
public class AsientoId implements Serializable {

    private UUID partida;
    private Short posicion;

    @Override
    public boolean equals(Object o) {
        return o instanceof AsientoId otro && Objects.equals(partida, otro.partida) && Objects.equals(posicion, otro.posicion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(partida, posicion);
    }
}
