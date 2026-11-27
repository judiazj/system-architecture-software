package co.edu.unal.cartas.unit;

import co.edu.unal.cartas.reglas.api.Carta;
import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.CodigoCondicion;
import co.edu.unal.cartas.reglas.condiciones.ConditionAward;
import co.edu.unal.cartas.reglas.condiciones.ConditionClaimValidator;
import co.edu.unal.cartas.reglas.condiciones.ConditionTieBreaker;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static co.edu.unal.cartas.unit.Cartas.c;
import static co.edu.unal.cartas.unit.Cartas.c2;
import static co.edu.unal.cartas.unit.Cartas.joker;
import static co.edu.unal.cartas.reglas.api.Palo.*;
import static co.edu.unal.cartas.reglas.api.Valor.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TF-07: validación completa de condiciones V3 (deriva D1), apilamiento de cuartas (RD-30) y kicker (RD-31). */
class CondicionesYDesempateTest {

    private final ConditionClaimValidator validador = new ConditionClaimValidator();
    private final ConditionTieBreaker desempate = new ConditionTieBreaker();
    private final CartaRegular retrato = c(Q, CORAZON);

    @Test
    void novenaYDecimaAdmitenComodinesYQuintaNo() {
        List<Carta> novena = List.of(c(DOS, DIAMANTE), c2(DOS, DIAMANTE), c(DOS, CORAZON), c2(DOS, CORAZON),
                c(DOS, PICA), c2(DOS, PICA), c(DOS, TREBOL), c2(DOS, TREBOL), joker(1));
        assertTrue(validador.esValido(CodigoCondicion.NOVENA, novena, retrato));

        List<Carta> quintaConJoker = List.of(
                c(SEIS, DIAMANTE), c(SEIS, CORAZON), c(SEIS, PICA), c(SEIS, TREBOL), joker(3));
        assertFalse(validador.esValido(CodigoCondicion.QUINTA, quintaConJoker, retrato));
    }

    @Test
    void condicionesAlineadasConCatalogoV3() {
        assertTrue(validador.esValido(CodigoCondicion.AS_DIAMANTE_DOS,
                List.of(c(AS, DIAMANTE), c2(AS, DIAMANTE)), retrato));
        assertTrue(validador.esValido(CodigoCondicion.RETRATO, List.of(c2(Q, CORAZON)), retrato));
        assertFalse(validador.esValido(CodigoCondicion.RETRATO, List.of(c(Q, CORAZON)), retrato));
        assertTrue(validador.esValido(CodigoCondicion.CUARTA_RUSA_ROJA,
                List.of(c(K, DIAMANTE), c2(K, DIAMANTE), c(K, CORAZON), c2(K, CORAZON)), retrato));
        assertTrue(validador.esValido(CodigoCondicion.CUARTA_RUSA_NEGRA,
                List.of(c(DIEZ, PICA), c2(DIEZ, PICA), c(DIEZ, TREBOL), c2(DIEZ, TREBOL)), retrato));
        assertTrue(validador.esValido(CodigoCondicion.CUARTA_ESCALERA,
                List.of(c(J, PICA), c(Q, PICA), c(K, PICA), c(AS, PICA)), retrato));
    }

    @Test
    void cuartaCruzadaApilaCuartaNormalYNoSePagaDosVeces() {
        ConditionAward award = new ConditionAward();
        UUID partida = UUID.randomUUID();
        Set<CodigoCondicion> ganadas = award.adjudicar(partida, 1, CodigoCondicion.CUARTA_CRUZADA, 2);
        assertEquals(Set.of(CodigoCondicion.CUARTA_CRUZADA, CodigoCondicion.CUARTA_NORMAL), ganadas);
        assertEquals(2, award.tokensPorPosicion(partida, 1).get(2));
        assertTrue(award.adjudicar(partida, 1, CodigoCondicion.CUARTA_NORMAL, 3).isEmpty());
    }

    @Test
    void kickerDesempataParAsDiamanteSobreAsCorazon() {
        int ganador = desempate.desempatar(CodigoCondicion.PAR_MAYOR, Map.of(
                1, List.of(c(AS, DIAMANTE), c2(AS, DIAMANTE)),
                2, List.of(c(AS, DIAMANTE), c(AS, CORAZON))));
        assertEquals(1, ganador);
    }
}
