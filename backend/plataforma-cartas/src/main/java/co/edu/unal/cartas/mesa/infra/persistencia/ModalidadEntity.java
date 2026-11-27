package co.edu.unal.cartas.mesa.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Registro persistente de plug-ins del microkernel (ADR-03). Tabla mesa.modalidad. */
@Entity
@Table(schema = "mesa", name = "modalidad")
public class ModalidadEntity {

    @Id
    @Column(name = "codigo")
    private String codigo;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "id_plugin")
    private String idPlugin;

    @Column(name = "version_contrato")
    private Short versionContrato;

    @Column(name = "rondas_colchon")
    private Short rondasColchon;

    @Column(name = "max_recompras")
    private Short maxRecompras;

    @Column(name = "max_recargas")
    private Short maxRecargas;

    @Column(name = "sha256_plugin", length = 64, columnDefinition = "char(64)")
    private String sha256Plugin;

    protected ModalidadEntity() {
        // requerido por JPA
    }
}
