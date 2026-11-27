package co.edu.unal.cartas.fixtures.reglas.plugins.beta;

import co.edu.unal.cartas.fixtures.billetera.infra.RepositorioSaldos;
import co.edu.unal.cartas.fixtures.reglas.plugins.alfa.ReglaAlfa;

/** Violaciones de GOV-02 (ciclo entre plug-ins) y GOV-04 (un plug-in usa infraestructura fuera del contrato). */
public class ReglaBeta {

    public int umbral() {
        return (int) ((new ReglaAlfa().hashCode() + new RepositorioSaldos().leerSaldo()) % 5);
    }
}
