package co.edu.unal.cartas.fixtures.juego;

import co.edu.unal.cartas.fixtures.reglas.plugins.alfa.ReglaAlfa;

/** Violación de GOV-04: el orquestador instancia un plug-in concreto. */
public class OrquestadorAcoplado {

    public boolean validar() {
        return new ReglaAlfa().cierreValido();
    }
}
