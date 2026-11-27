package co.edu.unal.cartas.fixtures.billetera.infra;

import co.edu.unal.cartas.fixtures.mesa.MesaManager;

/** Violación de GOV-02: billetera depende de mesa y mesa de billetera (ciclo). */
public class RepositorioSaldos {

    public long leerSaldo() {
        return new MesaManager().asientosOcupados();
    }
}
