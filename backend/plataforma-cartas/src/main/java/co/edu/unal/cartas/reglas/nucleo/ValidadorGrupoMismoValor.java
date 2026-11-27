package co.edu.unal.cartas.reglas.nucleo;

import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;

import java.util.List;

/** RD-16: 3 o más cartas del mismo valor; hasta 8 naturales y hasta 10 con comodines. */
final class ValidadorGrupoMismoValor {

    private static final int MINIMO = 3;
    private static final int MAX_NATURALES = 8;
    private static final int MAX_TOTAL = 10;

    boolean esValido(List<Carta> cartas, ClasificadorComodines comodines) {
        if (cartas.size() < MINIMO || cartas.size() > MAX_TOTAL) {
            return false;
        }
        List<CartaRegular> naturales = cartas.stream()
                .filter(c -> !comodines.esComodin(c))
                .map(CartaRegular.class::cast)
                .toList();
        long valoresDistintos = naturales.stream().map(CartaRegular::valor).distinct().count();
        return naturales.size() <= MAX_NATURALES && valoresDistintos <= 1;
    }
}
