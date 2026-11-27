package co.edu.unal.cartas.billetera.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Línea inmutable; la suma por transacción es 0. Tabla billetera.linea_contable. */
@Entity
@Table(schema = "billetera", name = "linea_contable")
@IdClass(LineaContableId.class)
public class LineaContableEntity {

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_transaccion")
    private TransaccionContableEntity transaccion;

    @Id
    @Column(name = "numero_linea")
    private Short numeroLinea;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cuenta")
    private CuentaEntity cuenta;

    @Column(name = "monto")
    private BigDecimal monto;

    protected LineaContableEntity() {
        // requerido por JPA
    }
}
