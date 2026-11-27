package co.edu.unal.cartas.web;

import co.edu.unal.cartas.puntuacion.api.IRebuy;
import co.edu.unal.cartas.puntuacion.api.IStanding;
import co.edu.unal.cartas.puntuacion.api.ResultadoRecompra;
import co.edu.unal.cartas.puntuacion.api.VidaClasificacionVista;
import co.edu.unal.cartas.web.dto.RecompraRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** Adaptador REST del módulo Puntuación (Apuntado 51/101, recompras y clasificación; GOV-01). */
@RestController
@RequestMapping("/api/v1/mesas/{idPartida}/puntuacion")
@Tag(name = "Puntuación", description = "Clasificación de vidas materializadas (ADR-10) y recompras en Apuntado 51/101")
public final class PuntuacionController {

    private final IStanding standing;
    private final IRebuy rebuy;

    public PuntuacionController(IStanding standing, IRebuy rebuy) {
        this.standing = standing;
        this.rebuy = rebuy;
    }

    @GetMapping("/clasificacion")
    @Operation(summary = "Consultar clasificación actual de la partida",
            description = "Devuelve los acumulados vigentes de cada asiento frente al límite configurado (51 o 101; RD-34, ADR-10).")
    public List<VidaClasificacionVista> clasificacion(
            @PathVariable UUID idPartida,
            @RequestParam(defaultValue = "101") int limitePuntos) {
        return standing.clasificacion(idPartida, limitePuntos);
    }

    @PostMapping("/recompra")
    @Operation(summary = "Solicitar recompra de entrada en Apuntado",
            description = "Reincorpora a un jugador eliminado cobrando el 50 % de la entrada y heredando el peor puntaje vivo; requiere ≥ 2 vivos y máx. 2 recompras (RD-35, RD-36).")
    public ResultadoRecompra recomprar(
            @PathVariable UUID idPartida, @Valid @RequestBody RecompraRequest request) {
        return rebuy.recomprar(
                idPartida, request.posicion(), request.idJugador(),
                request.entradaMesa(), request.limitePuntos(), request.rondaActual());
    }
}
