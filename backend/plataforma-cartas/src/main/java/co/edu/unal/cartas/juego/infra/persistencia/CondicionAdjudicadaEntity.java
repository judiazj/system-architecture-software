package co.edu.unal.cartas.juego.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/** La PK garantiza un solo pago por condición y ronda (RD-24). Tabla juego.condicion_adjudicada. */
@Entity
@Table(schema = "juego", name = "condicion_adjudicada")
@IdClass(CondicionAdjudicadaId.class)
public class CondicionAdjudicadaEntity {

    @Id
    @Column(name = "id_partida")
    private UUID idPartida;

    @Id
    @Column(name = "numero_ronda")
    private Short numeroRonda;

    @Id
    @Column(name = "codigo_condicion")
    private String codigoCondicion;

    @OneToOne(optional = false)
    @JoinColumn(name = "id_reclamo")
    private ReclamoEntity reclamo;

    @Column(name = "adjudicada_en")
    private OffsetDateTime adjudicadaEn;

    protected CondicionAdjudicadaEntity() {
        // requerido por JPA
    }
}
