package co.edu.unal.cartas.arquitectura;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GOV-03. Mide la complejidad ciclomática de McCabe sobre el bytecode de cada método:
 * CC = 1 + saltos condicionales + casos de switch + manejadores catch. Los operadores
 * {@code &&} y {@code ||} generan saltos propios, igual que en la definición de McCabe.
 */
public final class ComplejidadCiclomatica {

    private ComplejidadCiclomatica() {
    }

    public static ArchCondition<JavaClass> maxima(int limite) {
        return new ArchCondition<>("tener métodos con complejidad ciclomática ≤ " + limite) {
            @Override
            public void check(JavaClass clase, ConditionEvents eventos) {
                medir(clase.getName()).forEach((metodo, cc) -> {
                    if (cc > limite) {
                        String msg = String.format("%s.%s tiene CC = %d (máximo %d)", clase.getName(), metodo, cc, limite);
                        eventos.add(SimpleConditionEvent.violated(clase, msg));
                    }
                });
            }
        };
    }

    /** Complejidad por método (nombre + descriptor) de la clase indicada. */
    public static Map<String, Integer> medir(String nombreClase) {
        String recurso = nombreClase.replace('.', '/') + ".class";
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(recurso)) {
            if (in == null) {
                throw new IllegalStateException("No se encontró el bytecode de " + nombreClase);
            }
            Map<String, Integer> resultado = new LinkedHashMap<>();
            new ClassReader(in).accept(new Visitante(resultado), ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            return resultado;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static final class Visitante extends ClassVisitor {

        private final Map<String, Integer> resultado;

        Visitante(Map<String, Integer> resultado) {
            super(Opcodes.ASM9);
            this.resultado = resultado;
        }

        @Override
        public MethodVisitor visitMethod(int acceso, String nombre, String descriptor, String firma, String[] excepciones) {
            boolean sintetico = (acceso & (Opcodes.ACC_SYNTHETIC | Opcodes.ACC_BRIDGE)) != 0;
            if (sintetico && !nombre.startsWith("lambda$")) {
                return null;
            }
            return new ContadorMetodo(nombre + descriptor, resultado);
        }
    }

    private static final class ContadorMetodo extends MethodVisitor {

        private final String metodo;
        private final Map<String, Integer> resultado;
        private int complejidad = 1;

        ContadorMetodo(String metodo, Map<String, Integer> resultado) {
            super(Opcodes.ASM9);
            this.metodo = metodo;
            this.resultado = resultado;
        }

        @Override
        public void visitJumpInsn(int opcode, Label etiqueta) {
            if (opcode != Opcodes.GOTO && opcode != Opcodes.JSR) {
                complejidad++;
            }
        }

        @Override
        public void visitTableSwitchInsn(int min, int max, Label porDefecto, Label... etiquetas) {
            complejidad += casosDistintos(porDefecto, etiquetas);
        }

        @Override
        public void visitLookupSwitchInsn(Label porDefecto, int[] claves, Label[] etiquetas) {
            complejidad += casosDistintos(porDefecto, etiquetas);
        }

        @Override
        public void visitTryCatchBlock(Label inicio, Label fin, Label manejador, String tipo) {
            if (tipo != null) {
                complejidad++;
            }
        }

        @Override
        public void visitEnd() {
            resultado.merge(metodo, complejidad, Integer::sum);
        }

        private static int casosDistintos(Label porDefecto, Label[] etiquetas) {
            return (int) Arrays.stream(etiquetas).filter(e -> e != porDefecto).distinct().count();
        }
    }
}
