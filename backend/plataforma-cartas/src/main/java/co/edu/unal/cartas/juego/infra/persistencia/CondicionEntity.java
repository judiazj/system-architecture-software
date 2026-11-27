package co.edu.unal.cartas.juego.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Catálogo de condiciones (RD-29). Tabla juego.condicion. */
@Entity
@Table(schema = "juego", name = "condicion")
public class CondicionEntity {

    @Id
    @Column(name = "codigo")
    private String codigo;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "fase")
    private String fase;

    @Column(name = "tokens")
    private Short tokens;

    @Column(name = "admite_comodin")
    private Boolean admiteComodin;

    @Column(name = "nivel_jerarquia")
    private Short nivelJerarquia;

    protected CondicionEntity() {
        // requerido por JPA
    }
}
