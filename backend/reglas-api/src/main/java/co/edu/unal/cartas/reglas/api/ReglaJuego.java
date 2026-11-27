package co.edu.unal.cartas.reglas.api;

import java.util.Map;

/**
 * Contrato del microkernel (ADR-02, ADR-03). Es la única abstracción de reglas que conoce el núcleo.
 * Cualquier cambio incompatible incrementa {@link #VERSION_CONTRATO}.
 */
public interface ReglaJuego {

    int VERSION_CONTRATO = 1;

    String modalidad();

    ResultadoValidacion validarCierre(DeclaracionCierre declaracion, CartaRegular retrato);

    /** Puntos de la ronda por posición de asiento; vacío si la modalidad no puntúa. */
    Map<Integer, Integer> puntuarRonda(CierreRonda cierre);

    boolean partidaTerminada(int jugadoresVivos);

    boolean permiteRecompra();
}
