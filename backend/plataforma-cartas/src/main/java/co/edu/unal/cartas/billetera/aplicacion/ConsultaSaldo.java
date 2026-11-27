package co.edu.unal.cartas.billetera.aplicacion;

import co.edu.unal.cartas.billetera.api.IConsultaSaldo;
import co.edu.unal.cartas.billetera.api.SaldoVista;
import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.LineaContable;
import co.edu.unal.cartas.billetera.dominio.TransaccionContable;
import co.edu.unal.cartas.billetera.dominio.puertos.ILedger;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Proyección derivada de saldos a partir del libro de doble partida (resuelve deriva D8, RF33, RD-05).
 * Permite abonar saldo ficticio en USD para demostración y pruebas del MVP mediante contrapartida EMISION_MVP.
 */
@Service
public final class ConsultaSaldo implements IConsultaSaldo {

    static final String PREFIJO_DISPONIBLE = "DISPONIBLE:";
    static final String PREFIJO_GARANTIA = "GARANTIA:";
    private static final String CUENTA_EMISION_MVP = "EMISION_MVP";

    private final ILedger ledger;

    public ConsultaSaldo(ILedger ledger) {
        this.ledger = ledger;
    }

    @Override
    public SaldoVista saldoDe(UUID idJugador) {
        Dinero disponible = ledger.saldoCuenta(PREFIJO_DISPONIBLE + idJugador);
        Dinero congelado = ledger.saldoTitularPorPrefijo(idJugador, PREFIJO_GARANTIA);
        return new SaldoVista(disponible.monto(), congelado.monto());
    }

    @Override
    public boolean acreditarSaldoFicticio(UUID idJugador, BigDecimal montoUsd, String claveIdempotencia) {
        Dinero monto = new Dinero(montoUsd);
        if (!monto.esPositivo()) {
            throw new IllegalArgumentException("El monto a acreditar debe ser mayor que cero");
        }
        String cuentaDisponible = PREFIJO_DISPONIBLE + idJugador;
        ledger.asociarTitular(cuentaDisponible, idJugador);
        TransaccionContable tx = new TransaccionContable(
                claveIdempotencia,
                "RECARGA",
                List.of(
                        new LineaContable(CUENTA_EMISION_MVP, monto.negar()),
                        new LineaContable(cuentaDisponible, monto)));
        return ledger.registrar(tx);
    }
}
