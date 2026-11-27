package co.edu.unal.cartas.arquitectura;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** GOV-04 (Compliance ADR-02, ADR-03, ADR-11): aislamiento estricto del microkernel de reglas. */
@AnalyzeClasses(packages = "co.edu.unal.cartas", importOptions = ImportOption.DoNotIncludeTests.class)
class Gov04AislamientoMicrokernelTest {

    @ArchTest
    static final ArchRule nadieConocePlugins = ReglasGobernanza.GOV_04_NADIE_CONOCE_PLUGINS;

    @ArchTest
    static final ArchRule orquestadorSoloContrato = ReglasGobernanza.GOV_04_ORQUESTADOR_SOLO_CONTRATO;

    @ArchTest
    static final ArchRule pluginsSoloContrato = ReglasGobernanza.GOV_04_PLUGINS_SOLO_CONTRATO;

    @ArchTest
    static final ArchRule contratoEstable = ReglasGobernanza.GOV_04_CONTRATO_ESTABLE;

    @ArchTest
    static final ArchRule pluginsEncapsulados = ReglasGobernanza.GOV_04_PLUGINS_ENCAPSULADOS;

    @ArchTest
    static final ArchRule reglasSinInfraestructura = ReglasGobernanza.GOV_04_REGLAS_SIN_INFRAESTRUCTURA;
}
