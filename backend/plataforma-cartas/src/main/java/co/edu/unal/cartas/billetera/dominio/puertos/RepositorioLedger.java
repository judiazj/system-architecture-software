package co.edu.unal.cartas.billetera.dominio.puertos;

import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.TransaccionContable;

import java.util.UUID;

/** Puerto secundario del libro contable de doble partida (ADR-04, DIP). */
public interface RepositorioLedger {

    boolean existe(String claveIdempotencia);

    void guardar(TransaccionContable transaccion);

    Dinero saldoCuenta(String cuenta);

    void asociarTitular(String cuenta, UUID idJugador);

    Dinero saldoTitularPorPrefijo(UUID idJugador, String prefijoCuenta);
}
