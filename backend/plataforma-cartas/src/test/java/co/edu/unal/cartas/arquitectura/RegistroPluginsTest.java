package co.edu.unal.cartas.arquitectura;

import co.edu.unal.cartas.reglas.api.IHandEvaluator;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.reglas.api.ProveedorRegla;
import co.edu.unal.cartas.reglas.api.ReglaJuego;
import co.edu.unal.cartas.reglas.nucleo.GameRuleResolver;
import co.edu.unal.cartas.reglas.nucleo.HandEvaluator;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * GOV-04 y ADR-11: verifica la carga externa desde plugins/*.jar, la verificación SHA-256,
 * el rechazo de versiones de contrato incompatibles y la ausencia de plug-ins en plataforma-cartas.
 */
class RegistroPluginsTest {

    private static final Path DIR_PLUGINS = Path.of(System.getProperty("cartas.plugins.dir", "../plugins"));

    @Test
    void plataformaNoEmpaquetaClasesDePlugins() {
        JavaClasses produccion = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("co.edu.unal.cartas");
        long clasesPlugin = produccion.stream()
                .filter(c -> c.getPackageName().startsWith("co.edu.unal.cartas.reglas.plugins"))
                .count();
        assertEquals(0, clasesPlugin, "ADR-11: plataforma-cartas no debe contener clases de reglas.plugins");
    }

    @Test
    void cargaExternaDesdeDirectorioPluginsDescubreAmbasModalidades() {
        assertTrue(Files.isDirectory(DIR_PLUGINS), "Debe existir el directorio externo de plug-ins: " + DIR_PLUGINS);
        GameRuleResolver resolver = new GameRuleResolver(new HandEvaluator(), DIR_PLUGINS, Set.of());
        assertEquals(Set.of("NORMAL", "APUNTADO"), resolver.modalidadesRegistradas());
    }

    @Test
    void verificaSha256YRechazaJarsNoRegistrados() throws Exception {
        Set<String> hashesReales;
        try (var archivos = Files.list(DIR_PLUGINS)) {
            hashesReales = archivos
                    .filter(p -> p.toString().endsWith(".jar"))
                    .map(GameRuleResolver::calcularSha256)
                    .collect(Collectors.toSet());
        }
        GameRuleResolver conHashesValidos = new GameRuleResolver(new HandEvaluator(), DIR_PLUGINS, hashesReales);
        assertEquals(Set.of("NORMAL", "APUNTADO"), conHashesValidos.modalidadesRegistradas());

        GameRuleResolver conHashInvalido = new GameRuleResolver(
                new HandEvaluator(), DIR_PLUGINS, Set.of("0000000000000000000000000000000000000000000000000000000000000000"));
        assertTrue(conHashInvalido.modalidadesRegistradas().isEmpty(),
                "ADR-11: un JAR con SHA-256 no autorizado no debe cargarse");
    }

    @Test
    void descartaProveedoresConOtraVersionDeContrato() {
        ProveedorRegla incompatible = new ProveedorRegla() {
            @Override public String modalidad() { return "FUTURA"; }
            @Override public int versionContrato() { return ReglaJuego.VERSION_CONTRATO + 99; }
            @Override public ReglaJuego crear(ParametrosRegla p, IHandEvaluator e) { return null; }
        };
        GameRuleResolver resolver = new GameRuleResolver(new HandEvaluator(), List.of(incompatible));
        assertTrue(resolver.modalidadesRegistradas().isEmpty());
    }
}
