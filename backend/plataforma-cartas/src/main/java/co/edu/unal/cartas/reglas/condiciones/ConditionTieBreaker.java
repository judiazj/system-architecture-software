package co.edu.unal.cartas.reglas.condiciones;

import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.CodigoCondicion;
import co.edu.unal.cartas.reglas.api.ITieBreak;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * ConditionTieBreaker (RD-30, RD-31): decide empates por jerarquía de valor y pinta (kicker),
 * incluyendo pares (A♦A♦ > A♦A♥ > A♥A♥) y cuartas de punta (más cartas de pinta superior).
 */
public final class ConditionTieBreaker implements ITieBreak {

    @Override
    public int desempatar(CodigoCondicion condicion, Map<Integer, List<Carta>> manosPorPosicion) {
        if (manosPorPosicion == null || manosPorPosicion.isEmpty()) {
            throw new IllegalArgumentException("Se requiere al menos un candidato para desempatar");
        }
        boolean buscaMenor = condicion == CodigoCondicion.MENOR || condicion == CodigoCondicion.PAR_MENOR;
        return manosPorPosicion.entrySet().stream()
                .max((a, b) -> compararCandidatos(a.getValue(), b.getValue(), buscaMenor))
                .map(Map.Entry::getKey)
                .orElseThrow();
    }

    private int compararCandidatos(List<Carta> manoA, List<Carta> manoB, boolean buscaMenor) {
        List<CartaRegular> ordenA = ordenarCartas(manoA, buscaMenor);
        List<CartaRegular> ordenB = ordenarCartas(manoB, buscaMenor);
        int limite = Math.min(ordenA.size(), ordenB.size());
        for (int i = 0; i < limite; i++) {
            int cmp = ordenA.get(i).compareTo(ordenB.get(i));
            if (cmp != 0) {
                return buscaMenor ? -cmp : cmp;
            }
        }
        return Integer.compare(ordenA.size(), ordenB.size());
    }

    private List<CartaRegular> ordenarCartas(List<Carta> cartas, boolean ascendente) {
        Comparator<CartaRegular> comparador = ascendente
                ? Comparator.naturalOrder()
                : Comparator.reverseOrder();
        return cartas.stream()
                .filter(CartaRegular.class::isInstance)
                .map(CartaRegular.class::cast)
                .sorted(comparador)
                .toList();
    }
}
