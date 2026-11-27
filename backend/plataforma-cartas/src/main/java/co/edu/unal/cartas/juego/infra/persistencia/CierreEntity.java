package co.edu.unal.cartas.juego.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Cierre de la ronda (0..1 por ronda). Tabla juego.cierre. */
@Entity
@Table(schema = "juego", name = "cierre")
@IdClass(CierreId.class)
public class CierreEntity {

    @Id
    @Column(name = "id_partida")
    private UUID idPartida;

    @Id
    @Column(name = "numero_ronda")
    private Short numeroRonda;

    @Column(name = "posicion_ganador")
    private Short posicionGanador;

    @ManyToOne(optional = false)
    @JoinColumn(name = "codigo_tipo_cierre")
    private TipoCierreEntity tipoCierre;

    @Column(name = "puntos_sobrantes")
    private Short puntosSobrantes;

    @Column(name = "declarado_en")
    private OffsetDateTime declaradoEn;

    protected CierreEntity() {
        // requerido por JPA
    }
}
