package co.edu.unal.cartas.mesa.infra.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Jugador autenticado por Keycloak (RF11). Tabla mesa.jugador. */
@Entity
@Table(schema = "mesa", name = "jugador")
public class JugadorEntity {

    @Id
    @Column(name = "id_jugador")
    private UUID idJugador;

    @Column(name = "alias")
    private String alias;

    @Column(name = "sujeto_idp")
    private String sujetoIdp;

    @Column(name = "creado_en")
    private OffsetDateTime creadoEn;

    protected JugadorEntity() {
        // requerido por JPA
    }
}
