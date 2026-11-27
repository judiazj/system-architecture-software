package co.edu.unal.cartas.reglas.plugins.apuntado;

import co.edu.unal.cartas.reglas.api.IHandEvaluator;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.reglas.api.ProveedorRegla;
import co.edu.unal.cartas.reglas.api.ReglaJuego;

/** Proveedor SPI público del plug-in Juego Apuntado 51/101 (ADR-03, ADR-11, GOV-04). */
public final class ProveedorReglaApuntado implements ProveedorRegla {

    @Override
    public String modalidad() {
        return ReglaApuntado.MODALIDAD;
    }

    @Override
    public int versionContrato() {
        return ReglaJuego.VERSION_CONTRATO;
    }

    @Override
    public ReglaJuego crear(ParametrosRegla parametros, IHandEvaluator evaluador) {
        return new ReglaApuntado(parametros, evaluador);
    }
}
