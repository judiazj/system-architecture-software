package co.edu.unal.cartas.arquitectura;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Autoverificación de fitness functions: cada regla debe FALLAR sobre los fixtures de
 * co.edu.unal.cartas.fixtures que introducen violaciones deliberadas.
 */
class AutoverificacionFitnessFunctionsTest {

    private static JavaClasses violaciones;

    @BeforeAll
    static void importarFixtures() {
        violaciones = new ClassFileImporter().importPackages("co.edu.unal.cartas.fixtures");
    }

    private static void debeDetectar(ArchRule regla) {
        assertThrows(AssertionError.class, () -> regla.check(violaciones));
    }

    @Test
    @DisplayName("GOV-01 detecta una vista que usa un repositorio")
    void gov01() {
        debeDetectar(ReglasGobernanza.GOV_01_UI_SIN_PERSISTENCIA);
    }

    @Test
    @DisplayName("GOV-02 detecta plug-ins acoplados y ciclos entre módulos")
    void gov02() {
        debeDetectar(ReglasGobernanza.GOV_02_PLUGINS_INDEPENDIENTES);
        debeDetectar(ReglasGobernanza.gov02ModulosSinCiclos("co.edu.unal.cartas.fixtures"));
    }

    @Test
    @DisplayName("GOV-03 detecta un validador con CC > 10")
    void gov03() {
        debeDetectar(ReglasGobernanza.GOV_03_CC_VALIDADORES);
        int cc = ComplejidadCiclomatica.medir("co.edu.unal.cartas.fixtures.reglas.validacion.ValidadorEnredado")
                .get("clasificar(I)Ljava/lang/String;");
        assertEquals(12, cc);
    }

    @Test
    @DisplayName("GOV-04 detecta un orquestador que conoce un plug-in")
    void gov04() {
        debeDetectar(ReglasGobernanza.GOV_04_NADIE_CONOCE_PLUGINS);
        debeDetectar(ReglasGobernanza.GOV_04_ORQUESTADOR_SOLO_CONTRATO);
        debeDetectar(ReglasGobernanza.GOV_04_PLUGINS_SOLO_CONTRATO);
    }

    @Test
    @DisplayName("GOV-06 y GOV-07 detectan java.util.Random y un *Manager")
    void gov06y07() {
        debeDetectar(ReglasGobernanza.GOV_06_SIN_ALEATORIO_PREDECIBLE);
        debeDetectar(ReglasGobernanza.GOV_07_SIN_ENTITY_TRAP);
    }
}
