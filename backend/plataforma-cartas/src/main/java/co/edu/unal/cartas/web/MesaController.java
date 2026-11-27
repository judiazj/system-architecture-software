package co.edu.unal.cartas.web;

import co.edu.unal.cartas.mesa.api.ISeatAdmission;
import co.edu.unal.cartas.mesa.api.ISeatRevocation;
import co.edu.unal.cartas.mesa.api.ITableSetup;
import co.edu.unal.cartas.mesa.api.PartidaVista;
import co.edu.unal.cartas.mesa.api.TipoMesaVista;
import co.edu.unal.cartas.web.dto.CrearPartidaRequest;
import co.edu.unal.cartas.web.dto.UnirsePartidaRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Adaptador REST del módulo Mesa. Solo conoce puertos api (GOV-01, GOV-05). */
@RestController
@RequestMapping("/api/v1/mesas")
@Tag(name = "Mesas", description = "Catálogo de tipos de mesa, creación de partidas, admisión y retiro de asientos")
public final class MesaController {

    private final ITableSetup tableSetup;
    private final ISeatAdmission seatAdmission;
    private final ISeatRevocation seatRevocation;

    public MesaController(ITableSetup tableSetup, ISeatAdmission seatAdmission, ISeatRevocation seatRevocation) {
        this.tableSetup = tableSetup;
        this.seatAdmission = seatAdmission;
        this.seatRevocation = seatRevocation;
    }

    @GetMapping("/tipos")
    @Operation(summary = "Listar tipos de mesa activos",
            description = "Devuelve el catálogo de tipos de mesa Normal y Apuntado con entrada, valor de token y colchón requerido (RD-37, RD-40).")
    public List<TipoMesaVista> listarTiposMesa() {
        return tableSetup.listarTiposMesa();
    }

    @PostMapping
    @Operation(summary = "Crear una nueva partida",
            description = "Registra una partida abierta a partir de un código del catálogo de tipos de mesa (CU-05, RF01).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Partida creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Tipo de mesa inexistente o datos inválidos")
    })
    public ResponseEntity<PartidaVista> crearPartida(@Valid @RequestBody CrearPartidaRequest request) {
        PartidaVista creada = tableSetup.crearPartida(
                request.codigoTipoMesa(), request.idAdministrador(), request.aliasAdministrador());
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping("/{idPartida}")
    @Operation(summary = "Consultar detalle de una partida",
            description = "Retorna estado de la partida, tipo de mesa y asientos ocupados (sin cartas privadas).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Partida encontrada"),
            @ApiResponse(responseCode = "404", description = "Partida no encontrada")
    })
    public ResponseEntity<PartidaVista> consultarPartida(
            @Parameter(description = "Identificador único de la partida") @PathVariable UUID idPartida) {
        return tableSetup.consultarPartida(idPartida)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{idPartida}/asientos")
    @Operation(summary = "Unirse a un asiento congelando garantía",
            description = "Verifica saldo disponible y congela entrada + colchón (20 tokens × valor × rondas; G1, CU-06, RD-40).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Jugador admitido en el asiento"),
            @ApiResponse(responseCode = "402", description = "Saldo insuficiente para cubrir entrada + colchón")
    })
    public ResponseEntity<Map<String, Object>> unirseAAsiento(
            @PathVariable UUID idPartida,
            @Valid @RequestBody UnirsePartidaRequest request) {
        boolean admitido = seatAdmission.admitir(
                idPartida, request.codigoTipoMesa(), request.posicion(), request.idJugador(), request.alias());
        if (!admitido) {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                    .body(Map.of("admitido", false, "motivo", "Saldo disponible insuficiente para entrada + colchón"));
        }
        return ResponseEntity.ok(Map.of("admitido", true, "posicion", request.posicion()));
    }

    @DeleteMapping("/{idPartida}/asientos/{posicion}")
    @Operation(summary = "Abandonar mesa voluntariamente",
            description = "Retira el asiento y libera el colchón no utilizado al saldo disponible (CU-28, RD-43).")
    public Map<String, Object> abandonarMesa(@PathVariable UUID idPartida, @PathVariable int posicion) {
        BigDecimal liberado = seatRevocation.retirarVoluntariamente(idPartida, posicion);
        return Map.of("retirado", true, "posicion", posicion, "colchonLiberadoUsd", liberado);
    }
}
