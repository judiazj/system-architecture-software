package co.edu.unal.cartas.arquitectura;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** GOV-01: la interfaz de usuario no accede a persistencia y cada módulo respeta puertos y adaptadores. */
@AnalyzeClasses(packages = "co.edu.unal.cartas", importOptions = ImportOption.DoNotIncludeTests.class)
class Gov01AislamientoCapasTest {

    @ArchTest
    static final ArchRule uiSinPersistencia = ReglasGobernanza.GOV_01_UI_SIN_PERSISTENCIA;

    @ArchTest
    static final ArchRule capasDentroDeCadaModulo = ReglasGobernanza.GOV_01_CAPAS;
}
