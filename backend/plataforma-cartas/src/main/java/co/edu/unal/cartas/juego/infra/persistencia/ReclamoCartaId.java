package co.edu.unal.cartas.juego.infra.persistencia;

import java.io.Serializable;
import java.util.Objects;

/** Llave compuesta de ReclamoCartaEntity. */
public class ReclamoCartaId implements Serializable {

    private Long reclamo;
    private String carta;

    @Override
    public boolean equals(Object o) {
        return o instanceof ReclamoCartaId otro && Objects.equals(reclamo, otro.reclamo) && Objects.equals(carta, otro.carta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reclamo, carta);
    }
}
