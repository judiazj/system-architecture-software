package co.edu.unal.cartas.transversal.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Diario inmutable de eventos de partida (GameJournal). Tabla auditoria.evento_partida. */
@Entity
@Table(schema = "auditoria", name = "evento_partida")
@IdClass(EventoPartidaId.class)
public class EventoPartidaEntity {

    @Id
    @Column(name = "id_partida")
    private UUID idPartida;

    @Id
    @Column(name = "secuencia")
    private Long secuencia;

    @Column(name = "tipo_evento")
    private String tipoEvento;

    @Column(name = "payload", columnDefinition = "jsonb")
    private String payload;

    @Column(name = "ocurrido_en")
    private OffsetDateTime ocurridoEn;

    protected EventoPartidaEntity() {
        // requerido por JPA
    }
}
