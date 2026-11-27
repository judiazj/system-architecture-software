package co.edu.unal.cartas.juego.infra.persistencia;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Llave compuesta de RondaEntity. */
public class RondaId implements Serializable {

    private UUID idPartida;
    private Short numero;

    @Override
    public boolean equals(Object o) {
        return o instanceof RondaId otro && Objects.equals(idPartida, otro.idPartida) && Objects.equals(numero, otro.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPartida, numero);
    }
}
