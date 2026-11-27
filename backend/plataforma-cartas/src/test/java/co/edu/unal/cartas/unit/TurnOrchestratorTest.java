package co.edu.unal.cartas.unit;

import co.edu.unal.cartas.juego.api.ITableCommands;
import co.edu.unal.cartas.juego.api.ResultadoComando;
import co.edu.unal.cartas.juego.api.VistaPrivadaMesa;
import co.edu.unal.cartas.mesa.api.ISeatAdmission;
import co.edu.unal.cartas.mesa.api.ITableSetup;
import co.edu.unal.cartas.mesa.api.PartidaVista;
import co.edu.unal.cartas.billetera.api.IConsultaSaldo;
import co.edu.unal.cartas.reglas.api.DeclaracionCierre;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static co.edu.unal.cartas.reglas.api.Palo.*;
import static co.edu.unal.cartas.reglas.api.Valor.*;
import static co.edu.unal.cartas.unit.Cartas.c;
import static co.edu.unal.cartas.unit.Cartas.escalera;
import static co.edu.unal.cartas.unit.Cartas.grupo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TF-06 (deriva D3), TF-09 (versionTurno, timeout, desconexión) y CC-05 (vistas privadas sin cartas ajenas). */
@SpringBootTest
@ActiveProfiles("dev")
class TurnOrchestratorTest {

    @Autowired private IConsultaSaldo saldos;
    @Autowired private ITableSetup tableSetup;
    @Autowired private ISeatAdmission admission;
    @Autowired private ITableCommands comandos;

    @Test
    void flujoTurnoVistasPrivadasVersionTurnoDesconexionYD3() {
        UUID j1 = UUID.randomUUID();
        UUID j2 = UUID.randomUUID();
        saldos.acreditarSaldoFicticio(j1, new BigDecimal("100.00"), "t-" + j1);
        saldos.acreditarSaldoFicticio(j2, new BigDecimal("100.00"), "t-" + j2);

        PartidaVista partida = tableSetup.crearPartida("NORMAL-BASICA", j1, "Jugador1");
        assertTrue(admission.admitir(partida.idPartida(), "NORMAL-BASICA", 1, j1, "Jugador1"));
        assertTrue(admission.admitir(partida.idPartida(), "NORMAL-BASICA", 2, j2, "Jugador2"));

        ResultadoComando inicio = comandos.iniciarRonda(partida.idPartida());
        assertTrue(inicio.aceptado());

        VistaPrivadaMesa vista1 = comandos.vistaPrivada(partida.idPartida(), 1).orElseThrow();
        VistaPrivadaMesa vista2 = comandos.vistaPrivada(partida.idPartida(), 2).orElseThrow();
        // CC-05 / ESC-06: cada jugador ve solo sus cartas y las manos no se solapan
        assertTrue(vista1.misCartas().stream().noneMatch(vista2.misCartas()::contains));

        int enTurno = vista1.posicionEnTurno();
        int otro = enTurno == 1 ? 2 : 1;
        VistaPrivadaMesa vistaActual = enTurno == 1 ? vista1 : vista2;
        assertEquals(11, vistaActual.misCartas().size());

        // TF-09: comando con versionTurno vencida o asiento ajeno es rechazado
        assertFalse(comandos.descartar(partida.idPartida(), enTurno, 999L, vistaActual.misCartas().getFirst()).aceptado());
        assertFalse(comandos.descartar(partida.idPartida(), otro, vistaActual.versionTurno(), "AS-PICA-1").aceptado());

        // TF-06 / Deriva D3: declarar cierre con cartas que no están en la mano se bloquea
        DeclaracionCierre falsa = new DeclaracionCierre(List.of(
                grupo(c(SIETE, DIAMANTE), c(SIETE, CORAZON), c(SIETE, PICA), c(SIETE, TREBOL)),
                grupo(c(K, DIAMANTE), c(K, CORAZON), c(K, PICA)),
                escalera(c(TRES, TREBOL), c(CUATRO, TREBOL), c(CINCO, TREBOL))),
                List.of(), c(NUEVE, PICA), false);
        ResultadoComando cierreFalso = comandos.declararCierre(
                partida.idPartida(), enTurno, vistaActual.versionTurno(), falsa);
        assertFalse(cierreFalso.aceptado());

        // Descarte válido avanza turno e incrementa versionTurno
        String cartaADescartar = vistaActual.misCartas().getFirst();
        ResultadoComando descarte = comandos.descartar(
                partida.idPartida(), enTurno, vistaActual.versionTurno(), cartaADescartar);
        assertTrue(descarte.aceptado());
        assertNotEquals(vistaActual.versionTurno(), descarte.versionTurno());

        // TF-09 / RD-13: desconexión pasa turno y obliga al siguiente a robar del mazo (bloquea tomarDescarte)
        ResultadoComando desconexion = comandos.procesarDesconexion(partida.idPartida(), otro);
        assertTrue(desconexion.aceptado());
        VistaPrivadaMesa trasDesconexion = comandos.vistaPrivada(partida.idPartida(), enTurno).orElseThrow();
        assertTrue(trasDesconexion.roboObligatorioDelMazo());
        assertFalse(comandos.tomarDescarte(
                partida.idPartida(), trasDesconexion.posicionEnTurno(), trasDesconexion.versionTurno()).aceptado());
        assertTrue(comandos.robarDelMazo(
                partida.idPartida(), trasDesconexion.posicionEnTurno(), trasDesconexion.versionTurno()).aceptado());
    }
}
