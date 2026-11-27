package co.edu.unal.cartas.fixtures.mesa;

import co.edu.unal.cartas.fixtures.billetera.infra.RepositorioSaldos;

/** Violación de GOV-07 (Entity Trap) y parte del ciclo mesa ↔ billetera. */
public class MesaManager {

    public long asientosOcupados() {
        return 6;
    }

    public long saldoDeLaMesa() {
        return new RepositorioSaldos().leerSaldo();
    }
}
