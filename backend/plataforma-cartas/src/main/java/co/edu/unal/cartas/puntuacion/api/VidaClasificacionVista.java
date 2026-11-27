package co.edu.unal.cartas.puntuacion.api;

/** Proyección de la vida vigente de un asiento en el Apuntado 51/101 (ADR-10, RD-33..RD-36). */
public record VidaClasificacionVista(
        int posicion,
        int numeroVida,
        int puntajeInicial,
        int acumulado,
        boolean eliminado,
        int recomprasUsadas
) {
}
