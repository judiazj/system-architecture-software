package co.edu.unal.cartas.reglas.nucleo;

import co.edu.unal.cartas.reglas.api.IGameRuleResolver;
import co.edu.unal.cartas.reglas.api.IHandEvaluator;
import co.edu.unal.cartas.reglas.api.ParametrosRegla;
import co.edu.unal.cartas.reglas.api.ProveedorRegla;
import co.edu.unal.cartas.reglas.api.ReglaJuego;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.ServiceLoader;
import java.util.stream.Stream;

/**
 * Registro del microkernel (ADR-02, ADR-03, ADR-11). Descubre plug-ins externos en {@code plugins/*.jar}
 * mediante {@link URLClassLoader} + {@link ServiceLoader} con verificación opcional de SHA-256 y
 * {@link ReglaJuego#VERSION_CONTRATO}. El núcleo nunca nombra una clase de plug-in (GOV-04).
 */
public final class GameRuleResolver implements IGameRuleResolver {

    private final Map<String, ProveedorRegla> proveedores;
    private final IHandEvaluator evaluador;

    public GameRuleResolver(IHandEvaluator evaluador) {
        this(evaluador, descubrirEnClasspath());
    }

    public GameRuleResolver(IHandEvaluator evaluador, Path directorioPlugins, Set<String> hashesPermitidos) {
        this(evaluador, descubrirDesdeDirectorioOClasspath(directorioPlugins, hashesPermitidos));
    }

    public GameRuleResolver(IHandEvaluator evaluador, Iterable<ProveedorRegla> descubiertos) {
        this.evaluador = evaluador;
        Map<String, ProveedorRegla> compatibles = new HashMap<>();
        for (ProveedorRegla proveedor : descubiertos) {
            if (proveedor.versionContrato() == ReglaJuego.VERSION_CONTRATO) {
                compatibles.put(proveedor.modalidad(), proveedor);
            }
        }
        this.proveedores = Collections.unmodifiableMap(compatibles);
    }

    @Override
    public ReglaJuego resolver(String modalidad, ParametrosRegla parametros) {
        ProveedorRegla proveedor = proveedores.get(modalidad);
        if (proveedor == null) {
            throw new IllegalArgumentException("No hay plug-in registrado para la modalidad " + modalidad);
        }
        return proveedor.crear(parametros, evaluador);
    }

    @Override
    public Set<String> modalidadesRegistradas() {
        return proveedores.keySet();
    }

    public static String calcularSha256(Path archivo) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(Files.readAllBytes(archivo));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el plug-in: " + archivo, e);
        }
    }

    private static List<ProveedorRegla> descubrirEnClasspath() {
        return ServiceLoader.load(ProveedorRegla.class).stream()
                .map(ServiceLoader.Provider::get)
                .toList();
    }

    private static List<ProveedorRegla> descubrirDesdeDirectorioOClasspath(
            Path directorioPlugins, Set<String> hashesPermitidos) {
        List<ProveedorRegla> resultado = new ArrayList<>();
        if (directorioPlugins != null && Files.isDirectory(directorioPlugins)) {
            resultado.addAll(cargarJarsExternos(directorioPlugins, hashesPermitidos));
        }
        if (resultado.isEmpty()) {
            resultado.addAll(descubrirEnClasspath());
        }
        return resultado;
    }

    private static List<ProveedorRegla> cargarJarsExternos(Path directorio, Set<String> hashesPermitidos) {
        List<ProveedorRegla> descubiertos = new ArrayList<>();
        try (Stream<Path> archivos = Files.list(directorio)) {
            List<Path> jars = archivos.filter(p -> p.toString().endsWith(".jar")).sorted().toList();
            for (Path jar : jars) {
                cargarJarSiAutorizado(jar, hashesPermitidos, descubiertos);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Error listando el directorio de plug-ins: " + directorio, e);
        }
        return descubiertos;
    }

    private static void cargarJarSiAutorizado(
            Path jar, Set<String> hashesPermitidos, List<ProveedorRegla> destino) throws IOException {
        if (hashesPermitidos != null && !hashesPermitidos.isEmpty()) {
            String sha256 = calcularSha256(jar);
            if (!hashesPermitidos.contains(sha256)) {
                return;
            }
        }
        URLClassLoader cargador = new URLClassLoader(
                new URL[] { jar.toUri().toURL() },
                ProveedorRegla.class.getClassLoader());
        ServiceLoader.load(ProveedorRegla.class, cargador).stream()
                .map(ServiceLoader.Provider::get)
                .forEach(destino::add);
    }
}
