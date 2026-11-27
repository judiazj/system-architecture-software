package co.edu.unal.cartas.juego.infra.persistencia;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Llave compuesta de CierreEntity. */
public class CierreId implements Serializable {

    private UUID idPartida;
    private Short numeroRonda;

    @Override
    public boolean equals(Object o) {
        return o instanceof CierreId otro && Objects.equals(idPartida, otro.idPartida) && Objects.equals(numeroRonda, otro.numeroRonda);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPartida, numeroRonda);
    }
}
