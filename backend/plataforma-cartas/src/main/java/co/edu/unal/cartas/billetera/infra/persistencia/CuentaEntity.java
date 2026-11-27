package co.edu.unal.cartas.billetera.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** Cuenta del libro: DISPONIBLE, GARANTIA, BOLSA o CASA. Tabla billetera.cuenta. */
@Entity
@Table(schema = "billetera", name = "cuenta")
public class CuentaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cuenta")
    private Long idCuenta;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "id_jugador")
    private UUID idJugador;

    @Column(name = "id_partida")
    private UUID idPartida;

    protected CuentaEntity() {
        // requerido por JPA
    }
}
