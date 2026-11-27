package co.edu.unal.cartas.puntuacion.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.util.UUID;

/** Puntos de cada jugador en cada ronda: base de las rondas acumulativas a 51/101. Tabla puntuacion.resultado_ronda. */
@Entity
@Table(schema = "puntuacion", name = "resultado_ronda")
@IdClass(ResultadoRondaId.class)
public class ResultadoRondaEntity {

    @Id
    @Column(name = "id_partida")
    private UUID idPartida;

    @Id
    @Column(name = "numero_ronda")
    private Short numeroRonda;

    @Id
    @Column(name = "posicion")
    private Short posicion;

    @Column(name = "numero_vida")
    private Short numeroVida;

    @Column(name = "puntos")
    private Short puntos;

    protected ResultadoRondaEntity() {
        // requerido por JPA
    }
}
