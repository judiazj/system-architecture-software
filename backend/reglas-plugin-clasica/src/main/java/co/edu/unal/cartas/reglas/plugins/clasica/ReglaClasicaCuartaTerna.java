package co.edu.unal.cartas.reglas.plugins.clasica;

import co.edu.unal.cartas.reglas.api.CierreRonda;
import co.edu.unal.cartas.reglas.api.IHandEvaluator;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.reglas.api.ReglaBase;

import java.util.Map;

/** Juego Normal (Cierre Clásico 4-3-3): ronda única; cualquier cierre válido gana la bolsa (RD-21). */
final class ReglaClasicaCuartaTerna extends ReglaBase {

    static final String MODALIDAD = "NORMAL";

    ReglaClasicaCuartaTerna(ParametrosRegla parametros, IHandEvaluator evaluador) {
        super(parametros, evaluador);
    }

    @Override
    public String modalidad() {
        return MODALIDAD;
    }

    @Override
    public Map<Integer, Integer> puntuarRonda(CierreRonda cierre) {
        return Map.of();
    }

    @Override
    public boolean partidaTerminada(int jugadoresVivos) {
        return true;
    }

    @Override
    public boolean permiteRecompra() {
        return false;
    }
}
