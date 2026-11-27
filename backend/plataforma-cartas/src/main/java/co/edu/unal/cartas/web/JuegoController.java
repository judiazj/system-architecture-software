package co.edu.unal.cartas.web;

import co.edu.unal.cartas.juego.api.ITableCommands;
import co.edu.unal.cartas.juego.api.ResultadoComando;
import co.edu.unal.cartas.juego.api.VistaPrivadaMesa;
import co.edu.unal.cartas.web.dto.DeclararCierreRequest;
import co.edu.unal.cartas.web.dto.DescarteRequest;
import co.edu.unal.cartas.web.dto.ReclamoCondicionRequest;
import co.edu.unal.cartas.web.dto.TurnoRequest;
import co.edu.unal.cartas.web.dto.UltimaOportunidadRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Adaptador REST de comandos del turno y consulta de vista privada por asiento (GOV-01, ESC-06). */
@RestController
@RequestMapping("/api/v1/mesas/{idPartida}/juego")
@Tag(name = "Juego", description = "Flujo de turnos, reparto verificable, reclamo de condiciones, cierre y última oportunidad")
public final class JuegoController {

    private final ITableCommands comandos;

    public JuegoController(ITableCommands comandos) {
        this.comandos = comandos;
    }

    @PostMapping("/iniciar")
    @Operation(summary = "Iniciar ronda y repartir cartas",
            description = "Baraja 108 cartas con SecureRandom + compromiso SHA-256 (ADR-08), expone el Retrato y reparte 10/11 cartas (CU-08, CU-09).")
    public ResultadoComando iniciarRonda(@PathVariable UUID idPartida) {
        return comandos.iniciarRonda(idPartida);
    }

    @GetMapping("/vista/{posicion}")
    @Operation(summary = "Consultar vista privada del asiento",
            description = "Retorna únicamente las cartas del asiento consultado y el estado público de la mesa (ESC-06, CC-05).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vista privada disponible"),
            @ApiResponse(responseCode = "404", description = "No existe ronda activa para la partida")
    })
    public ResponseEntity<VistaPrivadaMesa> vistaPrivada(
            @PathVariable UUID idPartida, @PathVariable int posicion) {
        return comandos.vistaPrivada(idPartida, posicion)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/robar-mazo")
    @Operation(summary = "Robar carta del mazo",
            description = "Roba la carta superior del mazo; rebaraja descartes automáticamente si el mazo está vacío (RD-09, RD-14).")
    public ResultadoComando robarDelMazo(@PathVariable UUID idPartida, @Valid @RequestBody TurnoRequest req) {
        return comandos.robarDelMazo(idPartida, req.posicion(), req.versionTurno());
    }

    @PostMapping("/tomar-descarte")
    @Operation(summary = "Tomar última carta descartada",
            description = "Toma la carta del tope del pozo de descarte; bloqueado si hubo timeout o desconexión previa (RD-09, RD-11, RD-13).")
    public ResultadoComando tomarDescarte(@PathVariable UUID idPartida, @Valid @RequestBody TurnoRequest req) {
        return comandos.tomarDescarte(idPartida, req.posicion(), req.versionTurno());
    }

    @PostMapping("/descartar")
    @Operation(summary = "Descartar una carta de la mano",
            description = "Descarta la carta indicada, avanza el turno en sentido horario e incrementa versionTurno (RD-09).")
    public ResultadoComando descartar(@PathVariable UUID idPartida, @Valid @RequestBody DescarteRequest req) {
        return comandos.descartar(idPartida, req.posicion(), req.versionTurno(), req.codigoCarta());
    }

    @PostMapping("/jalar-retrato")
    @Operation(summary = "Jalar el Retrato",
            description = "Toma el Retrato en lugar de robar solo si el jugador ya posee 9 cartas de esa misma pinta (RD-10, CU-13).")
    public ResultadoComando jalarRetrato(@PathVariable UUID idPartida, @Valid @RequestBody TurnoRequest req) {
        return comandos.jalarRetrato(idPartida, req.posicion(), req.versionTurno());
    }

    @PostMapping("/condiciones/reclamar")
    @Operation(summary = "Reclamar condición en turno",
            description = "Valida las cartas mostradas frente a la condición (RD-24..RD-32) y la adjudica una sola vez por ronda.")
    public ResultadoComando reclamarCondicion(
            @PathVariable UUID idPartida, @Valid @RequestBody ReclamoCondicionRequest req) {
        return comandos.reclamarCondicion(
                idPartida, req.posicion(), req.versionTurno(), req.condicion(), req.codigosCartas());
    }

    @PostMapping("/cierre")
    @Operation(summary = "Declarar cierre de ronda (Tocar / Ganar / Empintado)",
            description = "Verifica propiedad de las 11 cartas (D3) y delega al plug-in de la modalidad (CU-01, CU-02, RD-19). Bloquea cierres inválidos sin penalización.")
    public ResultadoComando declararCierre(
            @PathVariable UUID idPartida, @Valid @RequestBody DeclararCierreRequest req) {
        return comandos.declararCierre(idPartida, req.posicion(), req.versionTurno(), req.aDominio());
    }

    @PostMapping("/ultima-oportunidad")
    @Operation(summary = "Ejecutar última oportunidad en Apuntado",
            description = "Permite a cada rival robar del mazo y reemplazar una carta o pasar tras un cierre en Apuntado (RD-22, CU-20).")
    public ResultadoComando ultimaOportunidad(
            @PathVariable UUID idPartida, @Valid @RequestBody UltimaOportunidadRequest req) {
        return comandos.ultimaOportunidad(
                idPartida, req.posicion(), req.versionTurno(), req.robarYReemplazar(), req.codigoCartaDescarte());
    }

    @PostMapping("/timeout")
    @Operation(summary = "Procesar vencimiento de turno (15 s)",
            description = "Aplica descarte automático si ya robó o pasa turno obligando robo del mazo; expulsa al 2.º timeout (RD-11, RD-12).")
    public ResultadoComando procesarTimeout(@PathVariable UUID idPartida, @Valid @RequestBody TurnoRequest req) {
        return comandos.procesarTimeout(idPartida, req.posicion(), req.versionTurno());
    }

    @PostMapping("/desconexion/{posicion}")
    @Operation(summary = "Procesar desconexión de un asiento",
            description = "Cede turno de inmediato obligando robo del mazo al siguiente y contabiliza timeout (RD-13, RF16).")
    public ResultadoComando procesarDesconexion(@PathVariable UUID idPartida, @PathVariable int posicion) {
        return comandos.procesarDesconexion(idPartida, posicion);
    }
}
