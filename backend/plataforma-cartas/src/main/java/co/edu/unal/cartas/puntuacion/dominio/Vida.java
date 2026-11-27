package co.edu.unal.cartas.puntuacion.dominio;

/**
 * Vida activa o cerrada de un asiento en Apuntado 51/101 (RD-35, ADR-10).
 * Mantiene el acumulado materializado coherente con los resultados de ronda.
 */
public record Vida(
        int posicion,
        int numeroVida,
        int puntajeInicial,
        int acumulado,
        int rondaInicio,
        Integer rondaEliminacion
) {

    public static final int MAX_VIDAS = 3;

    public Vida {
        if (numeroVida < 1 || numeroVida > MAX_VIDAS) {
            throw new IllegalArgumentException("El número de vida debe estar entre 1 y " + MAX_VIDAS);
        }
    }

    public static Vida inicial(int posicion) {
        return new Vida(posicion, 1, 0, 0, 1, null);
    }

    public boolean estaViva() {
        return rondaEliminacion == null;
    }

    public Vida sumarPuntos(int puntosRonda, int numeroRonda, int limitePuntos) {
        int nuevoAcumulado = acumulado + puntosRonda;
        Integer eliminadaEn = nuevoAcumulado >= limitePuntos ? numeroRonda : null;
        return new Vida(posicion, numeroVida, puntajeInicial, nuevoAcumulado, rondaInicio, eliminadaEn);
    }

    public int recomprasUsadas() {
        return numeroVida - 1;
    }
}
