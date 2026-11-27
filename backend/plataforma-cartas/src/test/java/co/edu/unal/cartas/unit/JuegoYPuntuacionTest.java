package co.edu.unal.cartas.unit;

import co.edu.unal.cartas.billetera.aplicacion.ConsultaSaldo;
import co.edu.unal.cartas.billetera.aplicacion.FundsHold;
import co.edu.unal.cartas.billetera.aplicacion.WalletLedger;
import co.edu.unal.cartas.billetera.infra.persistencia.RepositorioLedgerEnMemoria;
import co.edu.unal.cartas.juego.api.MazoPreparado;
import co.edu.unal.cartas.juego.aplicacion.DeckManagement;
import co.edu.unal.cartas.mesa.dominio.Asiento;
import co.edu.unal.cartas.mesa.dominio.EstadoAsiento;
import co.edu.unal.cartas.puntuacion.api.ResultadoRecompra;
import co.edu.unal.cartas.puntuacion.aplicacion.Rebuy;
import co.edu.unal.cartas.puntuacion.aplicacion.TournamentStanding;
import co.edu.unal.cartas.puntuacion.dominio.Vida;
import co.edu.unal.cartas.puntuacion.infra.persistencia.RepositorioVidasEnMemoria;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TF-02, TF-10, TF-11, TF-12 y ADR-08: mazo verificable, límite 51/101, recompras y alias UTF-8. */
class JuegoYPuntuacionTest {

    @Test
    void mazoVerificableContiene108CartasYHashSha256() {
        DeckManagement deck = new DeckManagement();
        MazoPreparado preparado = deck.prepararMazoBarajado();
        assertEquals(107, preparado.mazoRestante().size());
        assertNotNull(preparado.retrato());
        assertEquals(64, preparado.compromisoHash().length());
    }

    @Test
    void tf02LimiteExactoYAcumuladosNegativos() {
        TournamentStanding standing = new TournamentStanding(new RepositorioVidasEnMemoria());
        Map<Integer, Integer> acumulados = Map.of(1, -25, 2, 100, 3, 101);
        assertEquals(Set.of(3), standing.eliminados(acumulados, 101));
        assertEquals(100, standing.peorPuntajeVivo(acumulados, 101));
    }

    @Test
    void tf11RecompraConUnSoloVivoBloqueadaYTerceraRecompraRechazada() {
        WalletLedger ledger = new WalletLedger(new RepositorioLedgerEnMemoria());
        ConsultaSaldo saldos = new ConsultaSaldo(ledger);
        FundsHold hold = new FundsHold(ledger);
        RepositorioVidasEnMemoria repoVidas = new RepositorioVidasEnMemoria();
        TournamentStanding standing = new TournamentStanding(repoVidas);
        Rebuy rebuy = new Rebuy(repoVidas, standing, hold, evento -> { });

        UUID partida = UUID.randomUUID();
        UUID j3 = UUID.randomUUID();
        saldos.acreditarSaldoFicticio(j3, new BigDecimal("100.00"), "seed-j3");

        // Caso 1: solo 1 vivo → recompra bloqueada (RD-36)
        repoVidas.guardar(partida, new Vida(1, 1, 0, 20, 1, null));
        repoVidas.guardar(partida, new Vida(3, 1, 0, 105, 1, 3));
        assertFalse(rebuy.recomprar(partida, 3, j3, new BigDecimal("10.00"), 101, 3).aceptada());

        // Caso 2: 2 vivos → recompra válida hereda peor puntaje vivo (80)
        repoVidas.guardar(partida, new Vida(2, 1, 0, 80, 1, null));
        ResultadoRecompra r1 = rebuy.recomprar(partida, 3, j3, new BigDecimal("10.00"), 101, 3);
        assertTrue(r1.aceptada());
        assertEquals(2, r1.numeroVida());
        assertEquals(80, r1.puntajeHeredado());

        // Tercera recompra (vida 4) bloqueada (RD-35)
        repoVidas.guardar(partida, new Vida(3, 3, 80, 110, 5, 5));
        assertFalse(rebuy.recomprar(partida, 3, j3, new BigDecimal("10.00"), 101, 5).aceptada());
    }

    @Test
    void tf12AliasConCaracteresEspecialesYLongitudTreinta() {
        String alias = "Julián_Ñandú_12345678901234567";
        assertEquals(30, alias.length());
        Asiento asiento = new Asiento(1, UUID.randomUUID(), alias, EstadoAsiento.ACTIVO, 0);
        assertEquals(alias, asiento.alias());
    }
}
