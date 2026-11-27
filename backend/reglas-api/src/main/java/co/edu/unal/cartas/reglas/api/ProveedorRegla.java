package co.edu.unal.cartas.reglas.api;

/**
 * Punto de extensión del microkernel (SPI / Abstract Factory). Cada plug-in publica un proveedor en
 * META-INF/services; el registro del núcleo lo descubre sin nombrar ninguna clase concreta (GOV-04, ADR-11).
 */
public interface ProveedorRegla {

    String modalidad();

    int versionContrato();

    ReglaJuego crear(ParametrosRegla parametros, IHandEvaluator evaluador);
}
