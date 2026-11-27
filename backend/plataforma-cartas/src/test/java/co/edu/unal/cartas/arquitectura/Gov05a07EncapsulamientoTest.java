package co.edu.unal.cartas.arquitectura;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** GOV-05 a GOV-07: acceso entre módulos solo por api, barajado criptográfico y prevención del Entity Trap. */
@AnalyzeClasses(packages = "co.edu.unal.cartas", importOptions = ImportOption.DoNotIncludeTests.class)
class Gov05a07EncapsulamientoTest {

    @ArchTest
    static final ArchRule billeteraSoloPorApi = ReglasGobernanza.gov05AccesoSoloPorApi("billetera");

    @ArchTest
    static final ArchRule mesaSoloPorApi = ReglasGobernanza.gov05AccesoSoloPorApi("mesa");

    @ArchTest
    static final ArchRule juegoSoloPorApi = ReglasGobernanza.gov05AccesoSoloPorApi("juego");

    @ArchTest
    static final ArchRule puntuacionSoloPorApi = ReglasGobernanza.gov05AccesoSoloPorApi("puntuacion");

    @ArchTest
    static final ArchRule sinAleatorioPredecible = ReglasGobernanza.GOV_06_SIN_ALEATORIO_PREDECIBLE;

    @ArchTest
    static final ArchRule sinEntityTrap = ReglasGobernanza.GOV_07_SIN_ENTITY_TRAP;
}
