package co.edu.unal.cartas.juego.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Tokens y ajuste por tipo de cierre (RD-21). Tabla juego.tipo_cierre. */
@Entity
@Table(schema = "juego", name = "tipo_cierre")
public class TipoCierreEntity {

    @Id
    @Column(name = "codigo")
    private String codigo;

    @Column(name = "tokens")
    private Short tokens;

    @Column(name = "ajuste_puntos")
    private Short ajustePuntos;

    protected TipoCierreEntity() {
        // requerido por JPA
    }
}
