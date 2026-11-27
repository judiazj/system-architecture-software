package co.edu.unal.cartas.mesa.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Partida: agregado raíz de la mesa. Tabla mesa.partida. */
@Entity
@Table(schema = "mesa", name = "partida")
public class PartidaEntity {

    @Id
    @Column(name = "id_partida")
    private UUID idPartida;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_tipo_mesa")
    private TipoMesaEntity tipoMesa;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_administrador")
    private JugadorEntity administrador;

    @Column(name = "estado")
    private String estado;

    @Column(name = "creada_en")
    private OffsetDateTime creadaEn;

    @Column(name = "finalizada_en")
    private OffsetDateTime finalizadaEn;

    @Column(name = "compromiso_hash", length = 64, columnDefinition = "char(64)")
    private String compromisoHash;

    @Column(name = "sal_revelada")
    private String salRevelada;

    @Column(name = "version_plugin", length = 32, nullable = false)
    private String versionPlugin;

    @Version
    @Column(name = "version")
    private Integer version;

    protected PartidaEntity() {
        // requerido por JPA
    }
}
