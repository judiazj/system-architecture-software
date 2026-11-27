package co.edu.unal.cartas.billetera.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Transacción de doble partida; la clave de idempotencia evita liquidar dos veces. Tabla billetera.transaccion_contable. */
@Entity
@Table(schema = "billetera", name = "transaccion_contable")
public class TransaccionContableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_transaccion")
    private Long idTransaccion;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "clave_idempotencia")
    private String claveIdempotencia;

    @Column(name = "id_partida")
    private UUID idPartida;

    @Column(name = "numero_ronda")
    private Short numeroRonda;

    @Column(name = "registrada_en")
    private OffsetDateTime registradaEn;

    protected TransaccionContableEntity() {
        // requerido por JPA
    }
}
