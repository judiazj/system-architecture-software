package co.edu.unal.cartas.reglas.api;

/** Puntaje de cartas sueltas de un jugador perdedor al congelar las manos tras el cierre (RD-33). */
public record ManoFinal(int posicion, int puntosSueltas) {

    public ManoFinal {
        if (posicion < 1 || posicion > 6) {
            throw new IllegalArgumentException("La posición del asiento debe estar entre 1 y 6");
        }
        if (puntosSueltas < 0) {
            throw new IllegalArgumentException("Los puntos de cartas sueltas no pueden ser negativos");
        }
    }
}
