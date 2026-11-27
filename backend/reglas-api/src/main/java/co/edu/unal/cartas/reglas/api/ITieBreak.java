package co.edu.unal.cartas.reglas.api;

import java.util.List;
import java.util.Map;

/**
 * Puerto de desempate universal (kicker) y jerarquía de cuartas (RD-30, RD-31).
 * Recibe por asiento la mano o cartas mostradas y devuelve la posición ganadora del empate.
 */
public interface ITieBreak {

    int desempatar(CodigoCondicion condicion, Map<Integer, List<Carta>> manosPorPosicion);
}
