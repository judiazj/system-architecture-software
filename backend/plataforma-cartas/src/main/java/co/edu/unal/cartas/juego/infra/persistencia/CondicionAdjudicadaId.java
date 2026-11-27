package co.edu.unal.cartas.juego.infra.persistencia;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Llave compuesta de CondicionAdjudicadaEntity. */
public class CondicionAdjudicadaId implements Serializable {

    private UUID idPartida;
    private Short numeroRonda;
    private String codigoCondicion;

    @Override
    public boolean equals(Object o) {
        return o instanceof CondicionAdjudicadaId otro && Objects.equals(idPartida, otro.idPartida) && Objects.equals(numeroRonda, otro.numeroRonda) && Objects.equals(codigoCondicion, otro.codigoCondicion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPartida, numeroRonda, codigoCondicion);
    }
}
