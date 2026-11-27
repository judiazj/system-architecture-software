package co.edu.unal.cartas.reglas.condiciones;

import co.edu.unal.cartas.reglas.api.CodigoCondicion;
import co.edu.unal.cartas.reglas.api.IConditionAward;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ConditionAward (RD-24, RD-29, RD-30): garantiza una sola adjudicación por condición y ronda,
 * aplica el apilamiento de Cuarta Cruzada sobre Cuarta Normal y respeta el techo de 20 tokens por ronda.
 */
public final class ConditionAward implements IConditionAward {

    private static final int MAX_TOKENS_POR_RONDA = 20;

    private final Map<String, Map<CodigoCondicion, Integer>> rondas = new ConcurrentHashMap<>();

    @Override
    public synchronized Set<CodigoCondicion> adjudicar(
            UUID idPartida, int numeroRonda, CodigoCondicion condicion, int posicion) {
        Map<CodigoCondicion, Integer> registro = rondas.computeIfAbsent(
                clave(idPartida, numeroRonda), k -> new EnumMap<>(CodigoCondicion.class));
        if (registro.containsKey(condicion)) {
            return Set.of();
        }
        Set<CodigoCondicion> adjudicadas = EnumSet.noneOf(CodigoCondicion.class);
        if (tokensActuales(registro) + condicion.tokens() <= MAX_TOKENS_POR_RONDA) {
            registro.put(condicion, posicion);
            adjudicadas.add(condicion);
            apilarCuartaNormalSiAplica(registro, condicion, posicion, adjudicadas);
        }
        return Collections.unmodifiableSet(adjudicadas);
    }

    private void apilarCuartaNormalSiAplica(
            Map<CodigoCondicion, Integer> registro,
            CodigoCondicion condicion,
            int posicion,
            Set<CodigoCondicion> adjudicadas) {
        if (condicion == CodigoCondicion.CUARTA_CRUZADA
                && !registro.containsKey(CodigoCondicion.CUARTA_NORMAL)
                && tokensActuales(registro) + CodigoCondicion.CUARTA_NORMAL.tokens() <= MAX_TOKENS_POR_RONDA) {
            registro.put(CodigoCondicion.CUARTA_NORMAL, posicion);
            adjudicadas.add(CodigoCondicion.CUARTA_NORMAL);
        }
    }

    @Override
    public synchronized Map<Integer, Integer> tokensPorPosicion(UUID idPartida, int numeroRonda) {
        Map<CodigoCondicion, Integer> registro = rondas.getOrDefault(clave(idPartida, numeroRonda), Map.of());
        Map<Integer, Integer> totales = new HashMap<>();
        registro.forEach((condicion, posicion) -> totales.merge(posicion, condicion.tokens(), Integer::sum));
        return Map.copyOf(totales);
    }

    @Override
    public synchronized Map<CodigoCondicion, Integer> adjudicadasEnRonda(UUID idPartida, int numeroRonda) {
        Map<CodigoCondicion, Integer> registro = rondas.get(clave(idPartida, numeroRonda));
        return registro == null ? Map.of() : Map.copyOf(registro);
    }

    @Override
    public synchronized void reiniciarRonda(UUID idPartida, int numeroRonda) {
        rondas.put(clave(idPartida, numeroRonda), new EnumMap<>(CodigoCondicion.class));
    }

    private static int tokensActuales(Map<CodigoCondicion, Integer> registro) {
        return registro.keySet().stream().mapToInt(CodigoCondicion::tokens).sum();
    }

    private static String clave(UUID idPartida, int numeroRonda) {
        return idPartida + ":" + numeroRonda;
    }
}
