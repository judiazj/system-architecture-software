package co.edu.unal.cartas.billetera.dominio;

import co.edu.unal.cartas.billetera.dominio.puertos.ISettlementCalculator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * ConditionSettlement (RD-38): cada jugador paga a cada rival con más condiciones la diferencia
 * por el valor del token, sin comisión. Función pura verificable sin base de datos.
 */
@Component
public final class ConditionSettlement implements ISettlementCalculator {

    @Override
    public List<Transferencia> calcular(Map<Integer, Integer> tokensPorPosicion, Dinero valorToken) {
        List<Integer> posiciones = new ArrayList<>(new TreeMap<>(tokensPorPosicion).keySet());
        List<Transferencia> transferencias = new ArrayList<>();
        for (int i = 0; i < posiciones.size(); i++) {
            for (int j = i + 1; j < posiciones.size(); j++) {
                agregarSiHayDiferencia(transferencias, posiciones.get(i), posiciones.get(j),
                        tokensPorPosicion, valorToken);
            }
        }
        return transferencias;
    }

    private void agregarSiHayDiferencia(
            List<Transferencia> salida, int a, int b, Map<Integer, Integer> tokens, Dinero valor) {
        int diferencia = tokens.get(a) - tokens.get(b);
        if (diferencia > 0) {
            salida.add(new Transferencia(b, a, valor.por(diferencia)));
        } else if (diferencia < 0) {
            salida.add(new Transferencia(a, b, valor.por(-diferencia)));
        }
    }
}
