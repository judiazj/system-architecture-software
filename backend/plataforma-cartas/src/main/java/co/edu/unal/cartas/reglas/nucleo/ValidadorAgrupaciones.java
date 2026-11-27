package co.edu.unal.cartas.reglas.nucleo;

import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.Joker;

import java.util.List;

/** Fachada reutilizable de validación de agrupaciones para el validador de condiciones (SRP, GOV-03). */
public final class ValidadorAgrupaciones {

    private final ValidadorGrupoMismoValor grupos = new ValidadorGrupoMismoValor();
    private final ValidadorEscalera escaleras = new ValidadorEscalera();

    public boolean esAgrupacionValida(List<Carta> cartas, CartaRegular retrato, boolean admiteComodines) {
        if (!admiteComodines && contieneJoker(cartas)) {
            return false;
        }
        ClasificadorComodines comodines = new ClasificadorComodines(retrato, admiteComodines);
        return grupos.esValido(cartas, comodines) || escaleras.esValido(cartas, comodines);
    }

    public boolean esEscaleraNatural(List<Carta> cartas, CartaRegular retrato) {
        if (contieneJoker(cartas)) {
            return false;
        }
        return escaleras.esValido(cartas, new ClasificadorComodines(retrato, false));
    }

    private static boolean contieneJoker(List<Carta> cartas) {
        return cartas.stream().anyMatch(Joker.class::isInstance);
    }
}
