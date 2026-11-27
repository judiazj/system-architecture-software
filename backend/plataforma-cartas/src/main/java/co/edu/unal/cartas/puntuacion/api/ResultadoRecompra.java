package co.edu.unal.cartas.puntuacion.api;

/** Resultado de una solicitud de recompra en Apuntado (RD-35, RD-36). */
public record ResultadoRecompra(boolean aceptada, int numeroVida, int puntajeHeredado, String motivo) {

    public static ResultadoRecompra ok(int numeroVida, int puntajeHeredado) {
        return new ResultadoRecompra(true, numeroVida, puntajeHeredado, null);
    }

    public static ResultadoRecompra rechazada(String motivo) {
        return new ResultadoRecompra(false, 0, 0, motivo);
    }
}
