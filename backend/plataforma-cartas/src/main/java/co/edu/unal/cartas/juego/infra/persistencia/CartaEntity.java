package co.edu.unal.cartas.juego.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Las 108 cartas físicas con identidad propia (RD-02). Tabla juego.carta. */
@Entity
@Table(schema = "juego", name = "carta")
public class CartaEntity {

    @Id
    @Column(name = "codigo")
    private String codigo;

    @ManyToOne
    @JoinColumn(name = "codigo_valor")
    private ValorEntity valor;

    @ManyToOne
    @JoinColumn(name = "codigo_pinta")
    private PintaEntity pinta;

    @Column(name = "copia")
    private Short copia;

    @Column(name = "es_joker")
    private Boolean esJoker;

    protected CartaEntity() {
        // requerido por JPA
    }
}
