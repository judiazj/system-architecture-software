package co.edu.unal.cartas.billetera.aplicacion;

import co.edu.unal.cartas.billetera.api.IPotPayout;
import co.edu.unal.cartas.billetera.api.ResultadoPagoBolsa;
import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.LineaContable;
import co.edu.unal.cartas.billetera.dominio.TransaccionContable;
import co.edu.unal.cartas.billetera.dominio.puertos.ILedger;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * PotPayout (RD-39, RF30): entrega la bolsa acumulada al ganador descontando el rake del 5 % para la casa
 * con redondeo HALF_EVEN; las ganancias acreditan el saldo disponible del ganador (RD-43 [SUP]).
 */
@Service
public final class PotPayout implements IPotPayout {

    public static final int PORCENTAJE_RAKE = 5;
    private static final String CUENTA_CASA = "CASA";

    private final ILedger ledger;

    public PotPayout(ILedger ledger) {
        this.ledger = ledger;
    }

    @Override
    public synchronized ResultadoPagoBolsa pagarBolsa(UUID idPartida, UUID idGanador) {
        String cuentaBolsa = "BOLSA:" + idPartida;
        Dinero bolsa = ledger.saldoCuenta(cuentaBolsa);
        if (!bolsa.esPositivo()) {
            return new ResultadoPagoBolsa(Dinero.CERO.monto(), Dinero.CERO.monto(), Dinero.CERO.monto());
        }
        Dinero rake = bolsa.porcentaje(PORCENTAJE_RAKE);
        Dinero premioNeto = bolsa.restar(rake);
        List<LineaContable> lineas = new ArrayList<>();
        lineas.add(new LineaContable(cuentaBolsa, bolsa.negar()));
        if (premioNeto.esPositivo()) {
            lineas.add(new LineaContable("DISPONIBLE:" + idGanador, premioNeto));
        }
        if (rake.esPositivo()) {
            lineas.add(new LineaContable(CUENTA_CASA, rake));
        }
        ledger.registrar(new TransaccionContable("pago_bolsa:" + idPartida, "PAGO_BOLSA", lineas));
        return new ResultadoPagoBolsa(bolsa.monto(), premioNeto.monto(), rake.monto());
    }
}
