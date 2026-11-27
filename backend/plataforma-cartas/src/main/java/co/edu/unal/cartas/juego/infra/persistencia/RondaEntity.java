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

/** Ronda: relación 1:N acumulativa de la partida. Tabla juego.ronda. */
@Entity
@Table(schema = "juego", name = "ronda")
@IdClass(RondaId.class)
public class RondaEntity {

    @Id
    @Column(name = "id_partida")
    private UUID idPartida;

    @Id
    @Column(name = "numero")
    private Short numero;

    @Column(name = "posicion_inicial")
    private Short posicionInicial;

    @Column(name = "estado")
    private String estado;

    @ManyToOne(optional = false)
    @JoinColumn(name = "codigo_retrato")
    private CartaEntity retrato;

    @Column(name = "iniciada_en")
    private OffsetDateTime iniciadaEn;

    @Column(name = "cerrada_en")
    private OffsetDateTime cerradaEn;

    protected RondaEntity() {
        // requerido por JPA
    }
}
