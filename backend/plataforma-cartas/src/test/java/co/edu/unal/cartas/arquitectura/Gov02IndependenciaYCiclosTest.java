package co.edu.unal.cartas.arquitectura;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** GOV-02: los plug-ins no dependen entre sí y los módulos de dominio forman un DAG sin ciclos. */
@AnalyzeClasses(packages = "co.edu.unal.cartas", importOptions = ImportOption.DoNotIncludeTests.class)
class Gov02IndependenciaYCiclosTest {

    @ArchTest
    static final ArchRule pluginsIndependientes = ReglasGobernanza.GOV_02_PLUGINS_INDEPENDIENTES;

    @ArchTest
    static final ArchRule modulosSinCiclos = ReglasGobernanza.GOV_02_MODULOS_SIN_CICLOS;
}
