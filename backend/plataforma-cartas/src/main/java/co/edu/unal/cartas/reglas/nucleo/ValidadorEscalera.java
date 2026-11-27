package co.edu.unal.cartas.reglas.nucleo;

import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;

import java.util.List;

/**
 * RD-17: 3 a 10 cartas consecutivas de la misma pinta en secuencia circular (J-Q-K-A y K-A-2-3).
 * Los comodines rellenan huecos: la escalera es válida si el arco mínimo que cubre a las cartas
 * naturales en el ciclo de 13 valores cabe en el tamaño de la agrupación.
 */
final class ValidadorEscalera {

    private static final int CICLO = 13;
    private static final int MINIMO = 3;
    private static final int MAXIMO = 10;

    boolean esValido(List<Carta> cartas, ClasificadorComodines comodines) {
        if (cartas.size() < MINIMO || cartas.size() > MAXIMO) {
            return false;
        }
        List<CartaRegular> naturales = cartas.stream()
                .filter(c -> !comodines.esComodin(c))
                .map(CartaRegular.class::cast)
                .toList();
        if (!mismaPintaSinRepetidos(naturales)) {
            return false;
        }
        return arcoMinimo(naturales) <= cartas.size();
    }

    private boolean mismaPintaSinRepetidos(List<CartaRegular> naturales) {
        long pintas = naturales.stream().map(CartaRegular::palo).distinct().count();
        long valores = naturales.stream().map(CartaRegular::valor).distinct().count();
        return pintas <= 1 && valores == naturales.size();
    }

    private int arcoMinimo(List<CartaRegular> naturales) {
        if (naturales.isEmpty()) {
            return 0;
        }
        int[] posiciones = naturales.stream()
                .mapToInt(c -> c.valor().posicionCircular())
                .sorted()
                .toArray();
        int mayorHueco = CICLO - 1 - (posiciones[posiciones.length - 1] - posiciones[0]);
        for (int i = 1; i < posiciones.length; i++) {
            mayorHueco = Math.max(mayorHueco, posiciones[i] - posiciones[i - 1] - 1);
        }
        return CICLO - mayorHueco;
    }
}
