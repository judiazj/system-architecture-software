package co.edu.unal.cartas.puntuacion.infra.persistencia;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Llave compuesta de ResultadoRondaEntity. */
public class ResultadoRondaId implements Serializable {

    private UUID idPartida;
    private Short numeroRonda;
    private Short posicion;

    @Override
    public boolean equals(Object o) {
        return o instanceof ResultadoRondaId otro && Objects.equals(idPartida, otro.idPartida) && Objects.equals(numeroRonda, otro.numeroRonda) && Objects.equals(posicion, otro.posicion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPartida, numeroRonda, posicion);
    }
}
