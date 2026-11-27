package co.edu.unal.cartas.juego.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Catálogo de pintas (RD-03). Tabla juego.pinta. */
@Entity
@Table(schema = "juego", name = "pinta")
public class PintaEntity {

    @Id
    @Column(name = "codigo")
    private String codigo;

    @Column(name = "jerarquia")
    private Short jerarquia;

    @Column(name = "color")
    private String color;

    protected PintaEntity() {
        // requerido por JPA
    }
}
