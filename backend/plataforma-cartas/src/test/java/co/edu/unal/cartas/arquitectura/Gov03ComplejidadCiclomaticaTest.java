package co.edu.unal.cartas.arquitectura;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** GOV-03: complejidad ciclomática ≤ 10 en validadores, evaluadores y todo el módulo de reglas. */
@AnalyzeClasses(packages = "co.edu.unal.cartas", importOptions = ImportOption.DoNotIncludeTests.class)
class Gov03ComplejidadCiclomaticaTest {

    @ArchTest
    static final ArchRule complejidadValidadores = ReglasGobernanza.GOV_03_CC_VALIDADORES;
}
