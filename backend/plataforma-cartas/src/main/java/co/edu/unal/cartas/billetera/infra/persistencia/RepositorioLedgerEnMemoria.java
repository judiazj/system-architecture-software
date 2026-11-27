package co.edu.unal.cartas.billetera.infra.persistencia;

import co.edu.unal.cartas.billetera.dominio.Dinero;
import co.edu.unal.cartas.billetera.dominio.LineaContable;
import co.edu.unal.cartas.billetera.dominio.TransaccionContable;
import co.edu.unal.cartas.billetera.dominio.puertos.RepositorioLedger;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Adaptador del libro contable de doble partida (solo inserción, saldos derivados por suma de líneas; ADR-04).
 * Encapsulado en {@code billetera.infra} (GOV-05).
 */
@Repository
public class RepositorioLedgerEnMemoria implements RepositorioLedger {

    private final Map<String, TransaccionContable> transaccionesPorClave = new ConcurrentHashMap<>();
    private final List<LineaContable> libroLineas = new CopyOnWriteArrayList<>();
    private final Map<UUID, Set<String>> cuentasPorTitular = new ConcurrentHashMap<>();

    @Override
    public boolean existe(String claveIdempotencia) {
        return transaccionesPorClave.containsKey(claveIdempotencia);
    }

    @Override
    public synchronized void guardar(TransaccionContable transaccion) {
        if (transaccionesPorClave.putIfAbsent(transaccion.claveIdempotencia(), transaccion) != null) {
            throw new IllegalStateException("Clave de idempotencia duplicada: " + transaccion.claveIdempotencia());
        }
        libroLineas.addAll(transaccion.lineas());
    }

    @Override
    public Dinero saldoCuenta(String cuenta) {
        BigDecimal total = libroLineas.stream()
                .filter(l -> l.cuenta().equals(cuenta))
                .map(l -> l.monto().monto())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Dinero(total);
    }

    @Override
    public void asociarTitular(String cuenta, UUID idJugador) {
        cuentasPorTitular.computeIfAbsent(idJugador, k -> ConcurrentHashMap.newKeySet()).add(cuenta);
    }

    @Override
    public Dinero saldoTitularPorPrefijo(UUID idJugador, String prefijoCuenta) {
        Set<String> cuentas = cuentasPorTitular.getOrDefault(idJugador, Set.of());
        BigDecimal total = cuentas.stream()
                .filter(c -> c.startsWith(prefijoCuenta))
                .map(c -> saldoCuenta(c).monto())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Dinero(total);
    }
}
