package co.edu.unal.cartas.reglas.condiciones;

import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.CodigoCondicion;
import co.edu.unal.cartas.reglas.api.Color;
import co.edu.unal.cartas.reglas.api.IClaimValidation;
import co.edu.unal.cartas.reglas.api.Palo;
import co.edu.unal.cartas.reglas.api.Valor;
import co.edu.unal.cartas.reglas.nucleo.ValidadorAgrupaciones;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

/**
 * ConditionClaimValidator: verifica que las cartas mostradas cumplen la condición reclamada (RD-25, RD-29).
 * Patrón Strategy (EnumMap de predicados) para mantener la complejidad ciclomática ≤ 10 (GOV-03).
 * Alineado con el catálogo completo V3 (deriva D1) y excepción de comodines en Novena y Décima (RD-18).
 */
public final class ConditionClaimValidator implements IClaimValidation {

    private final ValidadorAgrupaciones agrupaciones = new ValidadorAgrupaciones();
    private final Map<CodigoCondicion, BiPredicate<List<Carta>, CartaRegular>> reglas =
            new EnumMap<>(CodigoCondicion.class);

    public ConditionClaimValidator() {
        registrarIniciales();
        registrarCuartasYTerna();
        registrarAgrupacionesMayores();
    }

    private void registrarIniciales() {
        reglas.put(CodigoCondicion.MAYOR, (c, r) -> esCartaNaturalUnica(c));
        reglas.put(CodigoCondicion.MENOR, (c, r) -> esCartaNaturalUnica(c));
        reglas.put(CodigoCondicion.PAR_MAYOR, (c, r) -> esParNatural(c));
        reglas.put(CodigoCondicion.PAR_MENOR, (c, r) -> esParNatural(c));
        reglas.put(CodigoCondicion.AS_DIAMANTE_UNO, (c, r) -> sonAsesDiamante(c, 1));
        reglas.put(CodigoCondicion.AS_DIAMANTE_DOS, (c, r) -> sonAsesDiamante(c, 2));
        reglas.put(CodigoCondicion.RETRATO, ConditionClaimValidator::esGemelaDelRetrato);
    }

    private void registrarCuartasYTerna() {
        reglas.put(CodigoCondicion.TERNA_RUSA, (c, r) -> mismoValorYColor(c, 3, null));
        reglas.put(CodigoCondicion.CUARTA_CRUZADA, (c, r) -> cuartaCruzada(c));
        reglas.put(CodigoCondicion.CUARTA_RUSA_ROJA, (c, r) -> mismoValorYColor(c, 4, Color.ROJO));
        reglas.put(CodigoCondicion.CUARTA_RUSA_NEGRA, (c, r) -> mismoValorYColor(c, 4, Color.NEGRO));
        reglas.put(CodigoCondicion.CUARTA_ESCALERA, (c, r) -> c.size() == 4 && agrupaciones.esEscaleraNatural(c, r));
        reglas.put(CodigoCondicion.CUARTA_NORMAL, (c, r) -> agrupacionDe(c, r, 4, false));
    }

    private void registrarAgrupacionesMayores() {
        reglas.put(CodigoCondicion.QUINTA, (c, r) -> agrupacionDe(c, r, 5, false));
        reglas.put(CodigoCondicion.SEXTA, (c, r) -> agrupacionDe(c, r, 6, false));
        reglas.put(CodigoCondicion.SEPTIMA, (c, r) -> agrupacionDe(c, r, 7, false));
        reglas.put(CodigoCondicion.OCTAVA, (c, r) -> agrupacionDe(c, r, 8, false));
        reglas.put(CodigoCondicion.NOVENA, (c, r) -> agrupacionDe(c, r, 9, true));
        reglas.put(CodigoCondicion.DECIMA, (c, r) -> agrupacionDe(c, r, 10, true));
    }

    @Override
    public boolean esValido(CodigoCondicion condicion, List<Carta> cartasMostradas, CartaRegular retrato) {
        BiPredicate<List<Carta>, CartaRegular> estrategia = reglas.get(condicion);
        return estrategia != null && cartasMostradas != null && estrategia.test(cartasMostradas, retrato);
    }

    private boolean agrupacionDe(List<Carta> cartas, CartaRegular retrato, int tamano, boolean admiteComodines) {
        return cartas.size() == tamano && agrupaciones.esAgrupacionValida(cartas, retrato, admiteComodines);
    }

    private static boolean esCartaNaturalUnica(List<Carta> cartas) {
        return cartas.size() == 1 && cartas.getFirst() instanceof CartaRegular;
    }

    private static boolean esParNatural(List<Carta> cartas) {
        List<CartaRegular> naturales = soloNaturales(cartas);
        return cartas.size() == 2 && naturales.size() == 2
                && naturales.get(0).valor() == naturales.get(1).valor();
    }

    private static boolean sonAsesDiamante(List<Carta> cartas, int cantidad) {
        List<CartaRegular> naturales = soloNaturales(cartas);
        return cartas.size() == cantidad && naturales.size() == cantidad
                && naturales.stream().allMatch(c -> c.valor() == Valor.AS && c.palo() == Palo.DIAMANTE)
                && naturales.stream().map(CartaRegular::copia).distinct().count() == cantidad;
    }

    private static boolean esGemelaDelRetrato(List<Carta> cartas, CartaRegular retrato) {
        return retrato != null && cartas.size() == 1
                && cartas.getFirst() instanceof CartaRegular regular
                && regular.esGemelaDe(retrato);
    }

    private static boolean mismoValorYColor(List<Carta> cartas, int tamano, Color colorEsperado) {
        List<CartaRegular> naturales = soloNaturales(cartas);
        if (cartas.size() != tamano || naturales.size() != tamano) {
            return false;
        }
        boolean mismoValor = naturales.stream().map(CartaRegular::valor).distinct().count() == 1;
        boolean mismoColor = naturales.stream().map(c -> c.palo().color()).distinct().count() == 1;
        boolean coincideColor = colorEsperado == null || naturales.getFirst().palo().color() == colorEsperado;
        return mismoValor && mismoColor && coincideColor;
    }

    private static boolean cuartaCruzada(List<Carta> cartas) {
        List<CartaRegular> naturales = soloNaturales(cartas);
        return cartas.size() == 4 && naturales.size() == 4
                && naturales.stream().map(CartaRegular::valor).distinct().count() == 1
                && naturales.stream().map(CartaRegular::palo).distinct().count() == 4;
    }

    private static List<CartaRegular> soloNaturales(List<Carta> cartas) {
        return cartas.stream()
                .filter(CartaRegular.class::isInstance)
                .map(CartaRegular.class::cast)
                .toList();
    }
}
