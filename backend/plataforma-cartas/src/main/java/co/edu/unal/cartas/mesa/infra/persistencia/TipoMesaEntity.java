package co.edu.unal.cartas.mesa.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Catálogo de tipos de mesa (RD-37). Tabla mesa.tipo_mesa. */
@Entity
@Table(schema = "mesa", name = "tipo_mesa")
public class TipoMesaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_mesa")
    private Integer idTipoMesa;

    @Column(name = "codigo")
    private String codigo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "codigo_modalidad")
    private ModalidadEntity modalidad;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "entrada_usd")
    private BigDecimal entradaUsd;

    @Column(name = "valor_token_usd")
    private BigDecimal valorTokenUsd;

    @Column(name = "limite_puntos")
    private Short limitePuntos;

    @Column(name = "umbral_sobrante")
    private Short umbralSobrante;

    @Column(name = "activo")
    private Boolean activo;

    protected TipoMesaEntity() {
        // requerido por JPA
    }
}
