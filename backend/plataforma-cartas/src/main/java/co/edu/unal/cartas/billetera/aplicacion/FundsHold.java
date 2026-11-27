package co.edu.unal.cartas.billetera.aplicacion;

import co.edu.unal.cartas.billetera.api.IFundsHold;
import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.LineaContable;
import co.edu.unal.cartas.billetera.dominio.TransaccionContable;
import co.edu.unal.cartas.billetera.dominio.puertos.ILedger;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * FundsHold (G1, RD-40, RD-43): congela entrada hacia la bolsa y colchón hacia la cuenta de garantía;
 * libera el colchón no utilizado al abandonar o finalizar la partida.
 */
@Service
public final class FundsHold implements IFundsHold {

    private final ILedger ledger;

    public FundsHold(ILedger ledger) {
        this.ledger = ledger;
    }

    @Override
    public synchronized boolean congelarGarantia(
            UUID idPartida, int posicion, UUID idJugador, BigDecimal entradaUsd, BigDecimal colchonUsd) {
        Dinero entrada = new Dinero(entradaUsd);
        Dinero colchon = new Dinero(colchonUsd);
        Dinero total = entrada.sumar(colchon);
        String cuentaDisponible = "DISPONIBLE:" + idJugador;
        if (!ledger.saldoCuenta(cuentaDisponible).esMayorOIgualQue(total)) {
            return false;
        }
        String cuentaGarantia = cuentaGarantia(idPartida, posicion);
        String cuentaBolsa = "BOLSA:" + idPartida;
        ledger.asociarTitular(cuentaGarantia, idJugador);
        TransaccionContable tx = new TransaccionContable(
                "ingreso:" + idPartida + ":" + posicion,
                "INGRESO",
                List.of(
                        new LineaContable(cuentaDisponible, total.negar()),
                        new LineaContable(cuentaBolsa, entrada),
                        new LineaContable(cuentaGarantia, colchon)));
        return ledger.registrar(tx);
    }

    @Override
    public synchronized boolean congelarRecompra(
            UUID idPartida, int posicion, UUID idJugador, int numeroVida, BigDecimal montoRecompraUsd) {
        Dinero monto = new Dinero(montoRecompraUsd);
        String cuentaDisponible = "DISPONIBLE:" + idJugador;
        if (!ledger.saldoCuenta(cuentaDisponible).esMayorOIgualQue(monto)) {
            return false;
        }
        TransaccionContable tx = new TransaccionContable(
                "recompra:" + idPartida + ":" + posicion + ":" + numeroVida,
                "RECOMPRA",
                List.of(
                        new LineaContable(cuentaDisponible, monto.negar()),
                        new LineaContable("BOLSA:" + idPartida, monto)));
        return ledger.registrar(tx);
    }

    @Override
    public synchronized BigDecimal liberarGarantia(UUID idPartida, int posicion, UUID idJugador) {
        String cuentaGarantia = cuentaGarantia(idPartida, posicion);
        Dinero restante = ledger.saldoCuenta(cuentaGarantia);
        if (!restante.esPositivo()) {
            return Dinero.CERO.monto();
        }
        TransaccionContable tx = new TransaccionContable(
                "liberacion:" + idPartida + ":" + posicion + ":" + idJugador,
                "LIBERACION",
                List.of(
                        new LineaContable(cuentaGarantia, restante.negar()),
                        new LineaContable("DISPONIBLE:" + idJugador, restante)));
        ledger.registrar(tx);
        return restante.monto();
    }

    @Override
    public BigDecimal saldoGarantia(UUID idPartida, int posicion) {
        return ledger.saldoCuenta(cuentaGarantia(idPartida, posicion)).monto();
    }

    private static String cuentaGarantia(UUID idPartida, int posicion) {
        return "GARANTIA:" + idPartida + ":" + posicion;
    }
}
