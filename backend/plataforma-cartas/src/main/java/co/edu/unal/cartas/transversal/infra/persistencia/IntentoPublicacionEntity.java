package co.edu.unal.cartas.transversal.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Contador persistente de reintentos por publicación del outbox (ADR-09). */
@Entity
@Table(name = "intento_publicacion", schema = "auditoria")
public class IntentoPublicacionEntity {

    @Id
    @Column(name = "id_publicacion", nullable = false)
    private UUID idPublicacion;

    @Column(name = "listener_id", nullable = false, length = 512)
    private String listenerId;

    @Column(name = "intentos", nullable = false)
    private short intentos;

    @Column(name = "ultimo_sqlstate", length = 10)
    private String ultimoSqlstate;

    @Column(name = "ultimo_error")
    private String ultimoError;

    @Column(name = "actualizado_en", nullable = false)
    private OffsetDateTime actualizadoEn;

    protected IntentoPublicacionEntity() {
    }

    public IntentoPublicacionEntity(UUID idPublicacion, String listenerId, short intentos,
                                    String ultimoSqlstate, String ultimoError, OffsetDateTime actualizadoEn) {
        this.idPublicacion = idPublicacion;
        this.listenerId = listenerId;
        this.intentos = intentos;
        this.ultimoSqlstate = ultimoSqlstate;
        this.ultimoError = ultimoError;
        this.actualizadoEn = actualizadoEn;
    }

    public UUID getIdPublicacion() { return idPublicacion; }
    public String getListenerId() { return listenerId; }
    public short getIntentos() { return intentos; }
    public String getUltimoSqlstate() { return ultimoSqlstate; }
    public String getUltimoError() { return ultimoError; }
    public OffsetDateTime getActualizadoEn() { return actualizadoEn; }
}
