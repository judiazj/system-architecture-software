package co.edu.unal.cartas.arquitectura;

import co.edu.unal.cartas.reglas.api.ProveedorRegla;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Catálogo de fitness functions GOV-01 a GOV-07 (ADR-01..ADR-11).
 * Las mismas reglas se ejecutan sobre producción y sobre los fixtures con violaciones deliberadas.
 */
public final class ReglasGobernanza {

    public static final int CC_MAXIMA = Integer.getInteger("cc.max", 10);

    private ReglasGobernanza() {
    }

    // ------------------------------------------------------------------ GOV-01 aislamiento de capas
    public static final ArchRule GOV_01_UI_SIN_PERSISTENCIA = noClasses()
            .that().resideInAPackage("..web..")
            .should().dependOnClassesThat().resideInAnyPackage("..infra..", "jakarta.persistence..", "java.sql..")
            .because("GOV-01: la interfaz de usuario solo usa puertos de entrada (api), nunca la persistencia");

    public static final ArchRule GOV_01_CAPAS = layeredArchitecture().consideringOnlyDependenciesInLayers()
            .layer("Presentacion").definedBy("..web..")
            .layer("API").definedBy("..api..")
            .layer("Aplicacion").definedBy("..aplicacion..")
            .layer("Dominio").definedBy("..dominio..")
            .layer("Infraestructura").definedBy("..infra..")
            .whereLayer("Presentacion").mayNotBeAccessedByAnyLayer()
            .whereLayer("Aplicacion").mayNotBeAccessedByAnyLayer()
            .whereLayer("Infraestructura").mayNotBeAccessedByAnyLayer()
            .whereLayer("Dominio").mayOnlyBeAccessedByLayers("Aplicacion", "Infraestructura")
            .because("GOV-01: puertos y adaptadores dentro de cada módulo (ADR-01, ADR-03)");

    // ------------------------------------------------------------------ GOV-02 independencia y ciclos
    public static final ArchRule GOV_02_PLUGINS_INDEPENDIENTES = slices()
            .matching("..reglas.plugins.(*)..")
            .should().notDependOnEachOther()
            .allowEmptyShould(true)
            .because("GOV-02: cada plug-in de reglas se agrega o retira sin afectar a los demás");

    public static ArchRule gov02ModulosSinCiclos(String paqueteBase) {
        return slices().matching(paqueteBase + ".(*)..").should().beFreeOfCycles()
                .because("GOV-02: las dependencias de retorno entre módulos viajan como eventos");
    }

    public static final ArchRule GOV_02_MODULOS_SIN_CICLOS = gov02ModulosSinCiclos("co.edu.unal.cartas");

    // ------------------------------------------------------------------ GOV-03 complejidad ciclomática
    public static final ArchRule GOV_03_CC_VALIDADORES = classes()
            .that().resideInAPackage("..reglas..")
            .or().haveSimpleNameEndingWith("Validator")
            .or().haveSimpleNameEndingWith("Evaluator")
            .or().haveSimpleNameStartingWith("Validador")
            .should(ComplejidadCiclomatica.maxima(CC_MAXIMA))
            .because("GOV-03: validadores y evaluadores con CC ≤ " + CC_MAXIMA);

    // ------------------------------------------------------------------ GOV-04 aislamiento del microkernel
    public static final ArchRule GOV_04_NADIE_CONOCE_PLUGINS = noClasses()
            .that().resideOutsideOfPackage("..reglas.plugins..")
            .should().dependOnClassesThat().resideInAPackage("..reglas.plugins..")
            .because("GOV-04: los plug-ins solo se descubren por ServiceLoader a través de ProveedorRegla");

    public static final ArchRule GOV_04_ORQUESTADOR_SOLO_CONTRATO = noClasses()
            .that().resideInAPackage("..juego..")
            .should().dependOnClassesThat().resideInAnyPackage("..reglas.nucleo..", "..reglas.plugins..",
                    "..reglas.condiciones..")
            .because("GOV-04: el orquestador solo conoce el contrato ReglaJuego (reglas.api)");

    public static final ArchRule GOV_04_PLUGINS_SOLO_CONTRATO = classes()
            .that().resideInAPackage("..reglas.plugins..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("..reglas.plugins..", "..reglas.api..", "java..")
            .allowEmptyShould(true)
            .because("GOV-04: un plug-in depende únicamente de la API estable de reglas");

    public static final ArchRule GOV_04_CONTRATO_ESTABLE = classes()
            .that().resideInAPackage("..reglas.api..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("..reglas.api..", "java..")
            .because("GOV-04: la API de reglas es abstracta y estable (I = 0)");

    public static final ArchRule GOV_04_PLUGINS_ENCAPSULADOS = classes()
            .that().resideInAPackage("..reglas.plugins..")
            .and().doNotImplement(ProveedorRegla.class)
            .should().notBePublic()
            .allowEmptyShould(true)
            .because("GOV-04: solo el proveedor del plug-in es visible; su lógica interna queda oculta");

    public static final ArchRule GOV_04_REGLAS_SIN_INFRAESTRUCTURA = noClasses()
            .that().resideInAPackage("..reglas..")
            .should().dependOnClassesThat().resideInAnyPackage("jakarta..", "org.springframework..", "..infra..")
            .because("GOV-04: las reglas son código puro que se prueba sin infraestructura");

    // ------------------------------------------------------------------ GOV-05 encapsulamiento de módulos
    public static ArchRule gov05AccesoSoloPorApi(String modulo) {
        return noClasses()
                .that().resideOutsideOfPackage("..cartas." + modulo + "..")
                .should().dependOnClassesThat().resideInAnyPackage("..cartas." + modulo + ".aplicacion..",
                        "..cartas." + modulo + ".dominio..", "..cartas." + modulo + ".infra..")
                .because("GOV-05: el módulo " + modulo + " solo se usa a través de su paquete api");
    }

    // ------------------------------------------------------------------ GOV-06 y GOV-07
    public static final ArchRule GOV_06_SIN_ALEATORIO_PREDECIBLE = noClasses()
            .that().resideInAnyPackage("..juego..", "..reglas..")
            .should().dependOnClassesThat().belongToAnyOf(java.util.Random.class)
            .because("GOV-06: el barajado usa SecureRandom con compromiso por hash");

    public static final ArchRule GOV_07_SIN_ENTITY_TRAP = noClasses()
            .should().haveSimpleNameEndingWith("Manager")
            .because("GOV-07: se prohíben componentes genéricos por entidad (Entity Trap)");
}
