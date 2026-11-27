package co.edu.unal.cartas.fixtures.web;

import co.edu.unal.cartas.fixtures.billetera.infra.RepositorioSaldos;

/** Violación de GOV-01: la capa de presentación consulta la persistencia directamente. */
public class ControladorAcoplado {

    public long saldo() {
        return new RepositorioSaldos().leerSaldo();
    }
}
