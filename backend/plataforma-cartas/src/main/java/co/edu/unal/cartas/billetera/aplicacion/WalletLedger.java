package co.edu.unal.cartas.billetera.aplicacion;

import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.TransaccionContable;
import co.edu.unal.cartas.billetera.dominio.puertos.ILedger;
import co.edu.unal.cartas.billetera.dominio.puertos.RepositorioLedger;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** WalletLedger: único escritor del libro contable de doble partida con idempotencia (ADR-04, GOV-05). */
@Service
public final class WalletLedger implements ILedger {

    private final RepositorioLedger repositorio;

    public WalletLedger(RepositorioLedger repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public synchronized boolean registrar(TransaccionContable transaccion) {
        if (repositorio.existe(transaccion.claveIdempotencia())) {
            return false;
        }
        repositorio.guardar(transaccion);
        return true;
    }

    @Override
    public Dinero saldoCuenta(String cuenta) {
        return repositorio.saldoCuenta(cuenta);
    }

    @Override
    public void asociarTitular(String cuenta, UUID idJugador) {
        repositorio.asociarTitular(cuenta, idJugador);
    }

    @Override
    public Dinero saldoTitularPorPrefijo(UUID idJugador, String prefijo) {
        return repositorio.saldoTitularPorPrefijo(idJugador, prefijo);
    }
}
