package co.edu.unal.cartas.billetera.aplicacion;

import co.edu.unal.cartas.billetera.api.IRoundSettlement;
import co.edu.unal.cartas.billetera.api.SolicitudLiquidacion;
import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.LineaContable;
import co.edu.unal.cartas.billetera.dominio.TransaccionContable;
import co.edu.unal.cartas.billetera.dominio.Transferencia;
import co.edu.unal.cartas.billetera.dominio.puertos.ILedger;
import co.edu.unal.cartas.billetera.dominio.puertos.ISettlementCalculator;
import co.edu.unal.cartas.billetera.dominio.puertos.ISolvency;
import co.edu.unal.cartas.transversal.eventos.IDomainEventPublisher;
import co.edu.unal.cartas.transversal.eventos.SolvenciaInsuficiente;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * RoundSettlementOrchestrator (RD-38, RD-41, R03, ADR-09): coordina en una transacción idempotente
 * la liquidación de condiciones por pares y verifica la solvencia mínima de los colchones.
 * Depende únicamente de abstracciones (ISettlementCalculator, ILedger, ISolvency; resuelve deriva D11).
 */
@Service
public final class RoundSettlementOrchestrator implements IRoundSettlement {

    private final ISettlementCalculator calculadora;
    private final ILedger ledger;
    private final ISolvency solvencia;
    private final IDomainEventPublisher eventos;

    public RoundSettlementOrchestrator(
            ISettlementCalculator calculadora,
            ILedger ledger,
            ISolvency solvencia,
            IDomainEventPublisher eventos) {
        this.calculadora = calculadora;
        this.ledger = ledger;
        this.solvencia = solvencia;
        this.eventos = eventos;
    }

    @Override
    public boolean liquidarRonda(SolicitudLiquidacion s) {
        Dinero valorToken = new Dinero(s.valorToken());
        List<Transferencia> transferencias = calculadora.calcular(s.tokensPorPosicion(), valorToken);
        List<LineaContable> lineas = construirLineas(s, transferencias);
        if (lineas.isEmpty()) {
            return true;
        }
        String clave = "liquidacion:" + s.idPartida() + ":" + s.numeroRonda();
        boolean registrada = ledger.registrar(new TransaccionContable(clave, "LIQUIDACION", lineas));
        if (registrada) {
            verificarSolvencias(s, valorToken);
        }
        return registrada;
    }

    private List<LineaContable> construirLineas(SolicitudLiquidacion s, List<Transferencia> transferencias) {
        List<LineaContable> lineas = new ArrayList<>();
        for (Transferencia t : transferencias) {
            lineas.add(new LineaContable(cuentaGarantia(s, t.posicionOrigen()), t.monto().negar()));
            lineas.add(new LineaContable(cuentaGarantia(s, t.posicionDestino()), t.monto()));
        }
        return lineas;
    }

    private void verificarSolvencias(SolicitudLiquidacion s, Dinero valorToken) {
        for (Map.Entry<Integer, Integer> asiento : s.tokensPorPosicion().entrySet()) {
            int posicion = asiento.getKey();
            Dinero colchonRestante = ledger.saldoCuenta(cuentaGarantia(s, posicion));
            if (!solvencia.esSolvente(colchonRestante, valorToken)) {
                eventos.publicar(new SolvenciaInsuficiente(s.idPartida(), posicion, null));
            }
        }
    }

    private static String cuentaGarantia(SolicitudLiquidacion s, int posicion) {
        return "GARANTIA:" + s.idPartida() + ":" + posicion;
    }
}
