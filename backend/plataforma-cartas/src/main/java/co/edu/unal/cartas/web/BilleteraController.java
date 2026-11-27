package co.edu.unal.cartas.web;

import co.edu.unal.cartas.billetera.api.IConsultaSaldo;
import co.edu.unal.cartas.billetera.api.ITopUp;
import co.edu.unal.cartas.billetera.api.SaldoVista;
import co.edu.unal.cartas.web.dto.AbonoFicticioRequest;
import co.edu.unal.cartas.web.dto.RecargaExpressRequest;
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

import java.util.Map;
import java.util.UUID;

/** Adaptador REST del módulo Billetera (libro de doble partida). Solo usa puertos api (GOV-01, GOV-05). */
@RestController
@RequestMapping("/api/v1/billetera")
@Tag(name = "Billetera", description = "Consulta de saldos derivados, fondeo ficticio MVP y recargas express en mesa")
public final class BilleteraController {

    private final IConsultaSaldo saldos;
    private final ITopUp recargas;

    public BilleteraController(IConsultaSaldo saldos, ITopUp recargas) {
        this.saldos = saldos;
        this.recargas = recargas;
    }

    @GetMapping("/saldos/{idJugador}")
    @Operation(summary = "Consultar saldo disponible y congelado",
            description = "Deriva el saldo en tiempo real sumando las líneas del libro contable de doble partida (RF33, ADR-04).")
    public SaldoVista saldo(@PathVariable UUID idJugador) {
        return saldos.saldoDe(idJugador);
    }

    @PostMapping("/saldos/ficticio")
    @Operation(summary = "Acreditar saldo ficticio USD (MVP)",
            description = "Registra un asiento balanceado idempotente para fondear jugadores en el MVP sin pasarela real (RD-05, RF34).")
    public ResponseEntity<Map<String, Object>> acreditarFicticio(@Valid @RequestBody AbonoFicticioRequest request) {
        boolean registrado = saldos.acreditarSaldoFicticio(
                request.idJugador(), request.montoUsd(), request.claveIdempotencia());
        SaldoVista saldoActual = saldos.saldoDe(request.idJugador());
        return ResponseEntity.ok(Map.of("registrado", registrado, "saldo", saldoActual));
    }

    @PostMapping("/recarga-express")
    @Operation(summary = "Realizar recarga express en mesa",
            description = "Transfiere desde saldo disponible al colchón de la mesa; máximo 2 recargas por Apuntado (RF32, RD-42).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultado de la recarga express")
    })
    public Map<String, Object> recargaExpress(@Valid @RequestBody RecargaExpressRequest request) {
        boolean aceptada = recargas.recargarEnMesa(
                request.idPartida(), request.posicion(), request.idJugador(), request.montoUsd());
        int usadas = recargas.recargasUsadas(request.idPartida(), request.idJugador());
        return Map.of("aceptada", aceptada, "recargasUsadas", usadas);
    }
}
