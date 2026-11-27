package co.edu.unal.cartas.mesa.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Asiento identificado por la partida (relación identificante). Tabla mesa.asiento. */
@Entity
@Table(schema = "mesa", name = "asiento")
@IdClass(AsientoId.class)
public class AsientoEntity {

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_partida")
    private PartidaEntity partida;

    @Id
    @Column(name = "posicion")
    private Short posicion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_jugador")
    private JugadorEntity jugador;

    @Column(name = "estado")
    private String estado;

    @Column(name = "timeouts")
    private Short timeouts;

    @Column(name = "recargas")
    private Short recargas;

    protected AsientoEntity() {
        // requerido por JPA
    }
}
