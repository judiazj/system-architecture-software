package co.edu.unal.cartas.juego.api;

/** Resultado estándar de cualquier comando de turno enviado a la mesa (CC-07, H3). */
public record ResultadoComando(boolean aceptado, String motivo, long versionTurno) {

    public static ResultadoComando ok() {
        return new ResultadoComando(true, null, 0L);
    }

    public static ResultadoComando ok(long versionTurno) {
        return new ResultadoComando(true, null, versionTurno);
    }

    public static ResultadoComando rechazado(String motivo) {
        return new ResultadoComando(false, motivo, -1L);
    }
}
