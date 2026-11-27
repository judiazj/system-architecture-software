package co.edu.unal.cartas.billetera.dominio.puertos;

import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.TransaccionContable;

import java.util.UUID;

/** Abstracción del libro contable dentro del módulo Billetera (resuelve deriva D11, DIP). */
public interface ILedger {

    boolean registrar(TransaccionContable transaccion);

    Dinero saldoCuenta(String cuenta);

    void asociarTitular(String cuenta, UUID idJugador);

    Dinero saldoTitularPorPrefijo(UUID idJugador, String prefijo);
}
