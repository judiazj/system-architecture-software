package co.edu.unal.cartas.fixtures.reglas.plugins.alfa;

import co.edu.unal.cartas.fixtures.reglas.plugins.beta.ReglaBeta;

import java.util.Random;

/** Violaciones de GOV-02 (depende del plug-in beta) y GOV-06 (usa java.util.Random). */
public class ReglaAlfa {

    public boolean cierreValido() {
        return new ReglaBeta().umbral() > new Random().nextInt(5);
    }
}
