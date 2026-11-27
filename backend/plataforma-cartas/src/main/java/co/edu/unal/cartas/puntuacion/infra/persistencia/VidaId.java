package co.edu.unal.cartas.puntuacion.infra.persistencia;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Llave compuesta de VidaEntity. */
public class VidaId implements Serializable {

    private UUID idPartida;
    private Short posicion;
    private Short numeroVida;

    @Override
    public boolean equals(Object o) {
        return o instanceof VidaId otro && Objects.equals(idPartida, otro.idPartida) && Objects.equals(posicion, otro.posicion) && Objects.equals(numeroVida, otro.numeroVida);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPartida, posicion, numeroVida);
    }
}
