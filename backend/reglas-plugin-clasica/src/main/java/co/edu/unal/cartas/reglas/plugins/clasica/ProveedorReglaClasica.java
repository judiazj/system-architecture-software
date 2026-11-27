package co.edu.unal.cartas.reglas.plugins.clasica;

import co.edu.unal.cartas.reglas.api.IHandEvaluator;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.reglas.api.ProveedorRegla;
import co.edu.unal.cartas.reglas.api.ReglaJuego;

/** Proveedor SPI público del plug-in Juego Normal (ADR-03, ADR-11, GOV-04). */
public final class ProveedorReglaClasica implements ProveedorRegla {

    @Override
    public String modalidad() {
        return ReglaClasicaCuartaTerna.MODALIDAD;
    }

    @Override
    public int versionContrato() {
        return ReglaJuego.VERSION_CONTRATO;
    }

    @Override
    public ReglaJuego crear(ParametrosRegla parametros, IHandEvaluator evaluador) {
        return new ReglaClasicaCuartaTerna(parametros, evaluador);
    }
}
