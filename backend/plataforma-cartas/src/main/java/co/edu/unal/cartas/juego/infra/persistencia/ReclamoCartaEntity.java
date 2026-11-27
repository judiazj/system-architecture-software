package co.edu.unal.cartas.juego.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Cartas mostradas en un reclamo (1FN: sin listas en columnas). Tabla juego.reclamo_carta. */
@Entity
@Table(schema = "juego", name = "reclamo_carta")
@IdClass(ReclamoCartaId.class)
public class ReclamoCartaEntity {

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_reclamo")
    private ReclamoEntity reclamo;

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "codigo_carta")
    private CartaEntity carta;

    protected ReclamoCartaEntity() {
        // requerido por JPA
    }
}
