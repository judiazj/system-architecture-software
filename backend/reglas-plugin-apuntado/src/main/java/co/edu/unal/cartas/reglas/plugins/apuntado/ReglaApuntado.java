package co.edu.unal.cartas.reglas.plugins.apuntado;

import co.edu.unal.cartas.reglas.api.CierreRonda;
import co.edu.unal.cartas.reglas.api.IHandEvaluator;
import co.edu.unal.cartas.reglas.api.ManoFinal;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.reglas.api.ReglaBase;
import co.edu.unal.cartas.reglas.api.TipoCierre;

import java.util.HashMap;
import java.util.Map;

/**
 * Apuntado con límite configurable (51 o 101). Con limitePuntos = 101 equivale a ReglaApuntado101.
 * Puntuación según RD-33 (toque suma sobrante; perfecto −10; empintado −25); fin con último en pie (RD-36).
 */
final class ReglaApuntado extends ReglaBase {

    static final String MODALIDAD = "APUNTADO";

    ReglaApuntado(ParametrosRegla parametros, IHandEvaluator evaluador) {
        super(parametros, evaluador);
        if (parametros.limitePuntos() == null
                || (parametros.limitePuntos() != 51 && parametros.limitePuntos() != 101)) {
            throw new IllegalArgumentException("El Apuntado requiere un límite de puntos de 51 o 101");
        }
    }

    @Override
    public String modalidad() {
        return MODALIDAD;
    }

    @Override
    public Map<Integer, Integer> puntuarRonda(CierreRonda cierre) {
        Map<Integer, Integer> puntos = new HashMap<>();
        for (ManoFinal perdedor : cierre.perdedores()) {
            puntos.put(perdedor.posicion(), perdedor.puntosSueltas());
        }
        puntos.put(cierre.posicionGanador(), puntosDelGanador(cierre));
        return Map.copyOf(puntos);
    }

    private int puntosDelGanador(CierreRonda cierre) {
        return cierre.tipoCierre() == TipoCierre.TOQUE
                ? cierre.sobrante()
                : cierre.tipoCierre().ajustePuntos();
    }

    @Override
    public boolean partidaTerminada(int jugadoresVivos) {
        return jugadoresVivos <= 1;
    }

    @Override
    public boolean permiteRecompra() {
        return true;
    }

    int limitePuntos() {
        return parametros.limitePuntos();
    }
}
