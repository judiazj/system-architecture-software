package co.edu.unal.cartas.reglas.nucleo;

import co.edu.unal.cartas.reglas.api.Agrupacion;
import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.DeclaracionCierre;
import co.edu.unal.cartas.reglas.api.EvaluacionDeclaracion;
import co.edu.unal.cartas.reglas.api.IHandEvaluator;
import co.edu.unal.cartas.reglas.api.TipoAgrupacion;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * HandEvaluatorComponent: verifica la declaración de cierre del jugador y calcula su sobrante.
 * No busca particiones (RD-19, planning v2) y no conoce ninguna modalidad (GOV-04).
 */
public final class HandEvaluator implements IHandEvaluator {

    private static final int CARTAS_EN_MANO = 10;
    private static final int MAX_SUELTAS = 2;

    private final ValidadorGrupoMismoValor grupos = new ValidadorGrupoMismoValor();
    private final ValidadorEscalera escaleras = new ValidadorEscalera();

    @Override
    public EvaluacionDeclaracion evaluar(DeclaracionCierre declaracion, CartaRegular retrato) {
        ClasificadorComodines comodines = new ClasificadorComodines(retrato, declaracion.gemelaComoComodin());
        List<Carta> mano = declaracion.cartasEnMano();
        if (mano.size() != CARTAS_EN_MANO) {
            return invalida("La declaración debe cubrir exactamente 10 cartas (recibidas: " + mano.size() + ")");
        }
        if (tieneCartasDuplicadas(declaracion.todasLasCartas())) {
            return invalida("La declaración contiene cartas físicas repetidas");
        }
        if (declaracion.sueltas().size() > MAX_SUELTAS) {
            return invalida("Se permiten como máximo 2 cartas sueltas al cerrar (RD-19)");
        }
        boolean agrupacionesOk = declaracion.agrupaciones().stream().allMatch(a -> esValida(a, comodines));
        if (!agrupacionesOk) {
            return invalida("Una o más agrupaciones no cumplen RD-16 (mismo valor) o RD-17 (escalera circular)");
        }
        int sobrante = declaracion.sueltas().stream().mapToInt(Carta::puntos).sum();
        return new EvaluacionDeclaracion(true, sobrante, esEmpintado(mano, comodines), null);
    }

    private boolean esValida(Agrupacion agrupacion, ClasificadorComodines comodines) {
        return agrupacion.tipo() == TipoAgrupacion.MISMO_VALOR
                ? grupos.esValido(agrupacion.cartas(), comodines)
                : escaleras.esValido(agrupacion.cartas(), comodines);
    }

    private boolean tieneCartasDuplicadas(List<Carta> cartas) {
        Set<String> codigos = new HashSet<>();
        for (Carta carta : cartas) {
            if (!codigos.add(carta.codigo())) {
                return true;
            }
        }
        return false;
    }

    /** Empintado: las 10 cartas de una pinta; los comodines cuentan (RD-21). */
    private boolean esEmpintado(List<Carta> mano, ClasificadorComodines comodines) {
        return mano.stream()
                .filter(c -> !comodines.esComodin(c))
                .map(c -> ((CartaRegular) c).palo())
                .distinct()
                .count() <= 1;
    }

    private static EvaluacionDeclaracion invalida(String motivo) {
        return new EvaluacionDeclaracion(false, -1, false, motivo);
    }
}
