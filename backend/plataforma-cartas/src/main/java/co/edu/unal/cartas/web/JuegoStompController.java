package co.edu.unal.cartas.web;

import co.edu.unal.cartas.juego.api.ITableCommands;
import co.edu.unal.cartas.juego.api.ResultadoComando;
import co.edu.unal.cartas.web.dto.DeclararCierreRequest;
import co.edu.unal.cartas.web.dto.DescarteRequest;
import co.edu.unal.cartas.web.dto.TurnoRequest;
import co.edu.unal.cartas.web.dto.UltimaOportunidadRequest;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.util.UUID;

/** Adaptador WebSocket STOMP para comandos en tiempo real de la mesa (ADR-07, GOV-01). */
@Controller
public final class JuegoStompController {

    private final ITableCommands comandos;

    public JuegoStompController(ITableCommands comandos) {
        this.comandos = comandos;
    }

    @MessageMapping("/mesas/{idPartida}/robar")
    @SendToUser("/queue/errores")
    public ResultadoComando robar(@DestinationVariable UUID idPartida, TurnoRequest req) {
        return comandos.robarDelMazo(idPartida, req.posicion(), req.versionTurno());
    }

    @MessageMapping("/mesas/{idPartida}/descartar")
    @SendToUser("/queue/errores")
    public ResultadoComando descartar(@DestinationVariable UUID idPartida, DescarteRequest req) {
        return comandos.descartar(idPartida, req.posicion(), req.versionTurno(), req.codigoCarta());
    }

    @MessageMapping("/mesas/{idPartida}/cierre")
    @SendToUser("/queue/errores")
    public ResultadoComando declararCierre(@DestinationVariable UUID idPartida, DeclararCierreRequest req) {
        return comandos.declararCierre(idPartida, req.posicion(), req.versionTurno(), req.aDominio());
    }

    @MessageMapping("/mesas/{idPartida}/ultima-oportunidad")
    @SendToUser("/queue/errores")
    public ResultadoComando ultimaOportunidad(@DestinationVariable UUID idPartida, UltimaOportunidadRequest req) {
        return comandos.ultimaOportunidad(
                idPartida, req.posicion(), req.versionTurno(), req.robarYReemplazar(), req.codigoCartaDescarte());
    }
}
