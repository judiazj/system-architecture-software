package co.edu.unal.cartas.juego.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Catálogo de valores y puntos (RD-03, RD-04). Tabla juego.valor. */
@Entity
@Table(schema = "juego", name = "valor")
public class ValorEntity {

    @Id
    @Column(name = "codigo")
    private String codigo;

    @Column(name = "orden")
    private Short orden;

    @Column(name = "puntos")
    private Short puntos;

    protected ValorEntity() {
        // requerido por JPA
    }
}
