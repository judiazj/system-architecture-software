package co.edu.unal.cartas.transversal.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Cola de mensajes muertos (DLQ) para eventos del outbox que fallan de forma permanente (ADR-09). */
@Entity
@Table(name = "evento_fallido", schema = "auditoria")
public class EventoFallidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento_fallido", nullable = false)
    private Long idEventoFallido;

    @Column(name = "id_publicacion", nullable = false, unique = true)
    private UUID idPublicacion;

    @Column(name = "listener_id", nullable = false, length = 512)
    private String listenerId;

    @Column(name = "tipo_evento", nullable = false, length = 512)
    private String tipoEvento;

    @Column(name = "carga_serializada", nullable = false)
    private String cargaSerializada;

    @Column(name = "intentos", nullable = false)
    private short intentos;

    @Column(name = "sqlstate", length = 10)
    private String sqlstate;

    @Column(name = "ultimo_error", nullable = false)
    private String ultimoError;

    @Column(name = "estado", nullable = false, length = 15)
    private String estado;

    @Column(name = "registrado_en", nullable = false)
    private OffsetDateTime registradoEn;

    @Column(name = "resuelto_en")
    private OffsetDateTime resueltoEn;

    protected EventoFallidoEntity() {
    }

    public EventoFallidoEntity(UUID idPublicacion, String listenerId, String tipoEvento, String cargaSerializada,
                               short intentos, String sqlstate, String ultimoError, String estado,
                               OffsetDateTime registradoEn) {
        this.idPublicacion = idPublicacion;
        this.listenerId = listenerId;
        this.tipoEvento = tipoEvento;
        this.cargaSerializada = cargaSerializada;
        this.intentos = intentos;
        this.sqlstate = sqlstate;
        this.ultimoError = ultimoError;
        this.estado = estado;
        this.registradoEn = registradoEn;
    }

    public Long getIdEventoFallido() { return idEventoFallido; }
    public UUID getIdPublicacion() { return idPublicacion; }
    public String getListenerId() { return listenerId; }
    public String getTipoEvento() { return tipoEvento; }
    public String getCargaSerializada() { return cargaSerializada; }
    public short getIntentos() { return intentos; }
    public String getSqlstate() { return sqlstate; }
    public String getUltimoError() { return ultimoError; }
    public String getEstado() { return estado; }
    public OffsetDateTime getRegistradoEn() { return registradoEn; }
    public OffsetDateTime getResueltoEn() { return resueltoEn; }
}
