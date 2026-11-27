package co.edu.unal.cartas.arquitectura;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaPackage;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.library.metrics.ArchitectureMetrics;
import com.tngtech.archunit.library.metrics.ComponentDependencyMetrics;
import com.tngtech.archunit.library.metrics.MetricsComponents;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Reporte automatizado de métricas estructurales de Robert C. Martin (Ca, Ce, I, A, D)
 * exportado a target/architecture-metrics.csv para el pipeline CI/CD (Sección 4.2 del Entregable 3).
 */
class ArchitectureMetricsTest {

    private static final String PAQUETE_BASE = "co.edu.unal.cartas";

    @Test
    void generaReporteMetricasAcoplamientoYSecuenciaPrincipal() throws IOException {
        JavaClasses clases = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(PAQUETE_BASE);

        Set<JavaPackage> subpaquetes = clases.getPackage(PAQUETE_BASE).getSubpackages();
        assertFalse(subpaquetes.isEmpty(), "Debe existir al menos un módulo de dominio bajo " + PAQUETE_BASE);

        MetricsComponents<JavaClass> componentes = MetricsComponents.fromPackages(subpaquetes);
        ComponentDependencyMetrics metricas = ArchitectureMetrics.componentDependencyMetrics(componentes);

        List<JavaPackage> ordenados = subpaquetes.stream()
                .sorted(Comparator.comparing(JavaPackage::getRelativeName))
                .toList();

        StringBuilder csv = new StringBuilder("modulo,Ca,Ce,I,A,D\n");
        for (JavaPackage paquete : ordenados) {
            String id = paquete.getName();
            int ca = metricas.getAfferentCoupling(id);
            int ce = metricas.getEfferentCoupling(id);
            double inestabilidad = sanitizar(metricas.getInstability(id));
            double abstraccion = sanitizar(metricas.getAbstractness(id));
            double distancia = sanitizar(metricas.getNormalizedDistanceFromMainSequence(id));

            assertTrue(ca >= 0 && ce >= 0, "Ca y Ce deben ser no negativos para " + id);
            csv.append(String.format(
                    Locale.ROOT,
                    "%s,%d,%d,%.3f,%.3f,%.3f%n",
                    paquete.getRelativeName(),
                    ca,
                    ce,
                    inestabilidad,
                    abstraccion,
                    distancia));
        }

        Path salida = Path.of("target", "architecture-metrics.csv");
        Files.createDirectories(salida.getParent());
        Files.writeString(salida, csv.toString(), StandardCharsets.UTF_8);

        assertTrue(Files.exists(salida), "El archivo architecture-metrics.csv debe generarse en target/");
    }

    private static double sanitizar(double valor) {
        return Double.isNaN(valor) || Double.isInfinite(valor) ? 0.0 : valor;
    }
}
