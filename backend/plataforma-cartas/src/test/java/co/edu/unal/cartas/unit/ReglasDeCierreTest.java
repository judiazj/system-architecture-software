package co.edu.unal.cartas.unit;

import co.edu.unal.cartas.reglas.api.CartaRegular;
import co.edu.unal.cartas.reglas.api.CierreRonda;
import co.edu.unal.cartas.reglas.api.DeclaracionCierre;
import co.edu.unal.cartas.reglas.api.ManoFinal;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.reglas.api.ReglaJuego;
import co.edu.unal.cartas.reglas.api.ResultadoValidacion;
import co.edu.unal.cartas.reglas.api.TipoCierre;
import co.edu.unal.cartas.reglas.nucleo.GameRuleResolver;
import co.edu.unal.cartas.reglas.nucleo.HandEvaluator;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static co.edu.unal.cartas.unit.Cartas.c;
import static co.edu.unal.cartas.unit.Cartas.c2;
import static co.edu.unal.cartas.unit.Cartas.escalera;
import static co.edu.unal.cartas.unit.Cartas.grupo;
import static co.edu.unal.cartas.unit.Cartas.joker;
import static co.edu.unal.cartas.reglas.api.Palo.CORAZON;
import static co.edu.unal.cartas.reglas.api.Palo.DIAMANTE;
import static co.edu.unal.cartas.reglas.api.Palo.PICA;
import static co.edu.unal.cartas.reglas.api.Palo.TREBOL;
import static co.edu.unal.cartas.reglas.api.Valor.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de reglas de cierre a través del microkernel externo (TF-01, TF-03, TF-04, TF-05, TF-06). */
class ReglasDeCierreTest {

    private static final Path DIR_PLUGINS = Path.of(System.getProperty("cartas.plugins.dir", "../plugins"));
    private static final GameRuleResolver REGISTRO = new GameRuleResolver(new HandEvaluator(), DIR_PLUGINS, Set.of());
    private static final ParametrosRegla NORMAL = new ParametrosRegla(5, null);
    private static final ParametrosRegla APUNTADO_101 = new ParametrosRegla(5, 101);
    private static final CartaRegular RETRATO = c(Q, CORAZON);

    private static ResultadoValidacion validar(ParametrosRegla p, DeclaracionCierre d) {
        String modalidad = p.limitePuntos() == null ? "NORMAL" : "APUNTADO";
        return REGISTRO.resolver(modalidad, p).validarCierre(d, RETRATO);
    }

    @Test
    void tf01ValoresLimiteDelSobranteYParametrosReglaD2() {
        assertThrows(IllegalArgumentException.class, () -> new ParametrosRegla(6, null));
        DeclaracionCierre toqueCinco = new DeclaracionCierre(List.of(
                grupo(c(DOS, DIAMANTE), c(DOS, CORAZON), c(DOS, PICA)),
                grupo(c(NUEVE, DIAMANTE), c(NUEVE, CORAZON), c2(NUEVE, CORAZON)),
                escalera(c(J, CORAZON), c2(Q, CORAZON), c(K, CORAZON))),
                List.of(c(CINCO, PICA)), c(AS, TREBOL), false);
        ResultadoValidacion conUmbral5 = validar(APUNTADO_101, toqueCinco);
        assertTrue(conUmbral5.valido());
        assertEquals(TipoCierre.TOQUE, conUmbral5.tipoCierre());
        assertEquals(5, conUmbral5.puntosSobrantes());
        assertFalse(validar(new ParametrosRegla(4, 101), toqueCinco).valido());
    }

    @Test
    void cuartaYDosTernasConSobranteCeroEsCierrePerfecto() {
        DeclaracionCierre d = new DeclaracionCierre(List.of(
                grupo(c(SIETE, DIAMANTE), c(SIETE, CORAZON), c(SIETE, PICA), c(SIETE, TREBOL)),
                grupo(c(K, DIAMANTE), c(K, CORAZON), c(K, PICA)),
                escalera(c(TRES, TREBOL), c(CUATRO, TREBOL), c(CINCO, TREBOL))),
                List.of(), c(NUEVE, PICA), false);
        ResultadoValidacion r = validar(NORMAL, d);
        assertTrue(r.valido());
        assertEquals(TipoCierre.PERFECTO, r.tipoCierre());
    }

    @Test
    void tf03EscalerasCircularesYComodinesEnExtremos() {
        DeclaracionCierre ka23 = new DeclaracionCierre(List.of(
                escalera(c(K, PICA), c(AS, PICA), c(DOS, PICA), c(TRES, PICA)),
                grupo(c(OCHO, DIAMANTE), c(OCHO, CORAZON), c(OCHO, TREBOL)),
                grupo(c(CUATRO, DIAMANTE), c(CUATRO, CORAZON), c(CUATRO, TREBOL))),
                List.of(), c(DIEZ, PICA), false);
        assertTrue(validar(NORMAL, ka23).valido());

        DeclaracionCierre escaleraDiezConJoker = new DeclaracionCierre(List.of(
                escalera(c(DOS, DIAMANTE), c(TRES, DIAMANTE), c(CUATRO, DIAMANTE), c(CINCO, DIAMANTE),
                        c(SEIS, DIAMANTE), c(SIETE, DIAMANTE), c(OCHO, DIAMANTE), c(NUEVE, DIAMANTE),
                        c(DIEZ, DIAMANTE), joker(1))),
                List.of(), c(AS, PICA), false);
        ResultadoValidacion r = validar(NORMAL, escaleraDiezConJoker);
        assertTrue(r.valido());
        assertEquals(TipoCierre.EMPINTADO, r.tipoCierre());
    }

    @Test
    void tf04GrupoOchoNaturalesMasDosComodinesYCuartaSoloComodines() {
        DeclaracionCierre diezDoses = new DeclaracionCierre(List.of(
                grupo(c(DOS, DIAMANTE), c2(DOS, DIAMANTE), c(DOS, CORAZON), c2(DOS, CORAZON),
                        c(DOS, PICA), c2(DOS, PICA), c(DOS, TREBOL), c2(DOS, TREBOL), joker(1), joker(2))),
                List.of(), c(AS, PICA), false);
        assertTrue(validar(NORMAL, diezDoses).valido());

        DeclaracionCierre cuartaComodines = new DeclaracionCierre(List.of(
                grupo(joker(1), joker(2), joker(3), joker(4)),
                grupo(c(K, DIAMANTE), c(K, CORAZON), c(K, PICA)),
                grupo(c(TRES, DIAMANTE), c(TRES, CORAZON), c(TRES, PICA))),
                List.of(), c(AS, PICA), false);
        assertTrue(validar(NORMAL, cuartaComodines).valido());
    }

    @Test
    void tf05GemelaDelRetratoOpcionalYRetratoNuncaEsComodin() {
        var grupos = List.of(
                grupo(c(CINCO, DIAMANTE), c(CINCO, PICA), c2(Q, CORAZON)),
                grupo(c(OCHO, DIAMANTE), c(OCHO, CORAZON), c(OCHO, TREBOL), joker(2)),
                grupo(c(TRES, DIAMANTE), c(TRES, CORAZON), c(TRES, TREBOL)));
        assertTrue(validar(NORMAL, new DeclaracionCierre(grupos, List.of(), c(AS, PICA), true)).valido());
        assertFalse(validar(NORMAL, new DeclaracionCierre(grupos, List.of(), c(AS, PICA), false)).valido());
    }

    @Test
    void tf06RechazaCartasRepetidasOTamanoIncorrecto() {
        DeclaracionCierre repetida = new DeclaracionCierre(List.of(
                grupo(c(SIETE, DIAMANTE), c(SIETE, DIAMANTE), c(SIETE, PICA), c(SIETE, TREBOL)),
                grupo(c(K, DIAMANTE), c(K, CORAZON), c(K, PICA)),
                escalera(c(TRES, TREBOL), c(CUATRO, TREBOL), c(CINCO, TREBOL))),
                List.of(), c(NUEVE, PICA), false);
        assertFalse(validar(NORMAL, repetida).valido());
    }

    @Test
    void apuntadoPuntuaToquePerfectoYEmpintadoSegunRD33() {
        ReglaJuego apuntado = REGISTRO.resolver("APUNTADO", APUNTADO_101);
        assertEquals(Map.of(1, -10, 2, 23, 3, 7),
                apuntado.puntuarRonda(new CierreRonda(1, TipoCierre.PERFECTO, 0,
                        List.of(new ManoFinal(2, 23), new ManoFinal(3, 7)))));
        assertEquals(Map.of(1, 4, 2, 15),
                apuntado.puntuarRonda(new CierreRonda(1, TipoCierre.TOQUE, 4, List.of(new ManoFinal(2, 15)))));
        assertEquals(Map.of(1, -25, 2, 30),
                apuntado.puntuarRonda(new CierreRonda(1, TipoCierre.EMPINTADO, 0, List.of(new ManoFinal(2, 30)))));
    }
}
