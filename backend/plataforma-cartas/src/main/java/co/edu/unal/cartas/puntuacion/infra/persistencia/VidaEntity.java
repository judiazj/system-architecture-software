package co.edu.unal.cartas.puntuacion.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.util.UUID;

/** Cada vida de un asiento en el Apuntado; la recompra abre una vida nueva con puntaje heredado (RD-35). Tabla puntuacion.vida. */
@Entity
@Table(schema = "puntuacion", name = "vida")
@IdClass(VidaId.class)
public class VidaEntity {

    @Id
    @Column(name = "id_partida")
    private UUID idPartida;

    @Id
    @Column(name = "posicion")
    private Short posicion;

    @Id
    @Column(name = "numero_vida")
    private Short numeroVida;

    @Column(name = "puntaje_inicial")
    private Short puntajeInicial;

    @Column(name = "ronda_inicio")
    private Short rondaInicio;

    @Column(name = "ronda_eliminacion")
    private Short rondaEliminacion;

    @Column(name = "acumulado", nullable = false)
    private Short acumulado;

    protected VidaEntity() {
        // requerido por JPA
    }
}
