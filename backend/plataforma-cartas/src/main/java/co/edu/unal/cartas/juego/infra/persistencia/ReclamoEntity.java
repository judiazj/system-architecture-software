package co.edu.unal.cartas.juego.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Reclamo de condición con cartas elegidas por el jugador (RD-25). Tabla juego.reclamo. */
@Entity
@Table(schema = "juego", name = "reclamo")
public class ReclamoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reclamo")
    private Long idReclamo;

    @Column(name = "id_partida")
    private UUID idPartida;

    @Column(name = "numero_ronda")
    private Short numeroRonda;

    @Column(name = "posicion")
    private Short posicion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "codigo_condicion")
    private CondicionEntity condicion;

    @Column(name = "resultado")
    private String resultado;

    @Column(name = "reclamado_en")
    private OffsetDateTime reclamadoEn;

    protected ReclamoEntity() {
        // requerido por JPA
    }
}
