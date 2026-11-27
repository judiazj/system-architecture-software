package co.edu.unal.cartas.unit;

import co.edu.unal.cartas.billetera.api.ResultadoPagoBolsa;
import co.edu.unal.cartas.billetera.api.SaldoVista;
import co.edu.unal.cartas.billetera.api.SolicitudLiquidacion;
import co.edu.unal.cartas.billetera.aplicacion.ConsultaSaldo;
import co.edu.unal.cartas.billetera.aplicacion.ExpressTopUp;
import co.edu.unal.cartas.billetera.aplicacion.FundsHold;
import co.edu.unal.cartas.billetera.aplicacion.PotPayout;
import co.edu.unal.cartas.billetera.aplicacion.RoundSettlementOrchestrator;
import co.edu.unal.cartas.billetera.aplicacion.WalletLedger;
import co.edu.unal.cartas.billetera.dominio.ConditionSettlement;
import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.LineaContable;
import co.edu.unal.cartas.billetera.dominio.SolvencyGuard;
import co.edu.unal.cartas.billetera.dominio.TransaccionContable;
import co.edu.unal.cartas.billetera.dominio.Transferencia;
import co.edu.unal.cartas.billetera.infra.persistencia.RepositorioLedgerEnMemoria;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TF-08: liquidación RD-38 (A+5, B-1, C-4), suma cero, idempotencia R03, rake 5 % RD-39 y recarga express RD-42. */
class BilleteraYLiquidacionTest {

    @Test
    void ejemploRd38NetosMasCincoMenosUnoMenosCuatro() {
        List<Transferencia> t = new ConditionSettlement().calcular(Map.of(1, 3, 2, 1, 3, 0), Dinero.usd("1"));
        Map<Integer, BigDecimal> neto = new HashMap<>();
        t.forEach(x -> {
            neto.merge(x.posicionDestino(), x.monto().monto(), BigDecimal::add);
            neto.merge(x.posicionOrigen(), x.monto().monto().negate(), BigDecimal::add);
        });
        assertEquals(0, new BigDecimal("5.00").compareTo(neto.get(1)));
        assertEquals(0, new BigDecimal("-1.00").compareTo(neto.get(2)));
        assertEquals(0, new BigDecimal("-4.00").compareTo(neto.get(3)));
    }

    @Test
    void transaccionDesbalanceadaSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> new TransaccionContable("x", "LIQUIDACION",
                List.of(new LineaContable("A", Dinero.usd("2")), new LineaContable("B", Dinero.usd("-1")))));
    }

    @Test
    void flujoCompletoGarantiaLiquidacionIdempotenteRakeYRecargaExpress() {
        WalletLedger ledger = new WalletLedger(new RepositorioLedgerEnMemoria());
        ConsultaSaldo saldos = new ConsultaSaldo(ledger);
        FundsHold hold = new FundsHold(ledger);
        PotPayout payout = new PotPayout(ledger);
        ExpressTopUp topUp = new ExpressTopUp(ledger);
        RoundSettlementOrchestrator orchestrator = new RoundSettlementOrchestrator(
                new ConditionSettlement(), ledger, new SolvencyGuard(), evento -> { });

        UUID partida = UUID.randomUUID();
        UUID j1 = UUID.randomUUID();
        UUID j2 = UUID.randomUUID();
        saldos.acreditarSaldoFicticio(j1, new BigDecimal("200.00"), "seed-1");
        saldos.acreditarSaldoFicticio(j2, new BigDecimal("200.00"), "seed-2");

        assertTrue(hold.congelarGarantia(partida, 1, j1, new BigDecimal("10.00"), new BigDecimal("60.00")));
        assertTrue(hold.congelarGarantia(partida, 2, j2, new BigDecimal("10.00"), new BigDecimal("60.00")));

        SaldoVista saldoJ1 = saldos.saldoDe(j1);
        assertEquals(new BigDecimal("130.00"), saldoJ1.disponible());
        assertEquals(new BigDecimal("60.00"), saldoJ1.congelado());

        SolicitudLiquidacion sol = new SolicitudLiquidacion(partida, 1, Map.of(1, 2, 2, 0), BigDecimal.ONE);
        assertTrue(orchestrator.liquidarRonda(sol));
        assertFalse(orchestrator.liquidarRonda(sol), "Reintento de liquidación debe ser idempotente (R03)");

        // Recarga express: máx. 2 (RD-42)
        assertTrue(topUp.recargarEnMesa(partida, 2, j2, new BigDecimal("10.00")));
        assertTrue(topUp.recargarEnMesa(partida, 2, j2, new BigDecimal("10.00")));
        assertFalse(topUp.recargarEnMesa(partida, 2, j2, new BigDecimal("10.00")));

        // Pago de bolsa con rake del 5 % (bolsa = 20.00 → rake = 1.00, premio = 19.00)
        ResultadoPagoBolsa pago = payout.pagarBolsa(partida, j1);
        assertEquals(new BigDecimal("20.00"), pago.bolsaTotal());
        assertEquals(new BigDecimal("19.00"), pago.premioNeto());
        assertEquals(new BigDecimal("1.00"), pago.rakeCasa());
    }
}
