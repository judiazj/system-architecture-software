package co.edu.unal.cartas.transversal.infra.persistencia;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Llave compuesta de EventoPartidaEntity. */
public class EventoPartidaId implements Serializable {

    private UUID idPartida;
    private Long secuencia;

    @Override
    public boolean equals(Object o) {
        return o instanceof EventoPartidaId otro && Objects.equals(idPartida, otro.idPartida) && Objects.equals(secuencia, otro.secuencia);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPartida, secuencia);
    }
}
