package co.edu.unal.cartas.billetera.aplicacion;

import co.edu.unal.cartas.billetera.api.ITopUp;
import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.LineaContable;
import co.edu.unal.cartas.billetera.dominio.TransaccionContable;
import co.edu.unal.cartas.billetera.dominio.puertos.ILedger;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ExpressTopUp (RD-42, RF32): permite hasta 2 recargas express en mesa por jugador en un Apuntado,
 * transfiriendo desde saldo disponible hacia el colchón de garantía antes de caer bajo el mínimo.
 */
@Service
public final class ExpressTopUp implements ITopUp {

    public static final int MAX_RECARGAS_POR_PARTIDA = 2;

    private final ILedger ledger;
    private final Map<String, Integer> contadorRecargas = new ConcurrentHashMap<>();

    public ExpressTopUp(ILedger ledger) {
        this.ledger = ledger;
    }

    @Override
    public synchronized boolean recargarEnMesa(UUID idPartida, int posicion, UUID idJugador, BigDecimal montoUsd) {
        String claveJugador = clave(idPartida, idJugador);
        int usadas = contadorRecargas.getOrDefault(claveJugador, 0);
        if (usadas >= MAX_RECARGAS_POR_PARTIDA) {
            return false;
        }
        Dinero monto = new Dinero(montoUsd);
        if (!monto.esPositivo()) {
            throw new IllegalArgumentException("El monto de la recarga express debe ser positivo");
        }
        String cuentaDisponible = "DISPONIBLE:" + idJugador;
        if (!ledger.saldoCuenta(cuentaDisponible).esMayorOIgualQue(monto)) {
            return false;
        }
        int numeroRecarga = usadas + 1;
        String cuentaGarantia = "GARANTIA:" + idPartida + ":" + posicion;
        ledger.asociarTitular(cuentaGarantia, idJugador);
        TransaccionContable tx = new TransaccionContable(
                "recarga_mesa:" + idPartida + ":" + posicion + ":" + numeroRecarga,
                "RECARGA",
                List.of(
                        new LineaContable(cuentaDisponible, monto.negar()),
                        new LineaContable(cuentaGarantia, monto)));
        if (ledger.registrar(tx)) {
            contadorRecargas.put(claveJugador, numeroRecarga);
            return true;
        }
        return false;
    }

    @Override
    public int recargasUsadas(UUID idPartida, UUID idJugador) {
        return contadorRecargas.getOrDefault(clave(idPartida, idJugador), 0);
    }

    private static String clave(UUID idPartida, UUID idJugador) {
        return idPartida + ":" + idJugador;
    }
}
