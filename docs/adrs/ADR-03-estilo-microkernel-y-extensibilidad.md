# ADR-03: Microkernel de reglas sobre un monolito modular, con extensión por SPI versionada

## Estado

Accepted. Refina ADR-01 y ADR-02; evolucionado por ADR-11 (Accepted) en el empaquetado externo de plug-ins sin modificar el contrato ni el SPI.

## Contexto

La sección 1.1 compara cuatro estilos frente al Top 3 (Extensibilidad, Rendimiento, Escalabilidad). El monolito modular gana en latencia y factibilidad, pero por sí solo deja al núcleo conociendo cada estrategia de reglas; el microkernel resuelve la variabilidad, pero aplicado a todo el sistema añade indirección donde no hay variabilidad.

Falta definir cómo se registra un plug-in, cómo se versiona el contrato y qué pasos exige incorporar una variante nueva (p. ej. 4-3-3 estricta, umbral < 5 o un límite distinto) sin tocar el núcleo.

Alternativas: (1) microkernel como estilo de todo el sistema; (2) monolito modular con Strategy y una fábrica en el núcleo que conoce todas las reglas; (3) arquitectura basada en servicios (Service-Based) con un servicio de reglas; (4) estilo híbrido: monolito modular + microkernel interno con SPI.

## Decisión

Se adopta la alternativa 4. El módulo Reglas se organiza como microkernel: reglas.api (contrato ReglaJuego v1, SPI ProveedorRegla, método plantilla ReglaBase), reglas.nucleo (core system: HandEvaluatorComponent y validadores atómicos) y reglas.plugins (un paquete por modalidad).

Registro: GameRuleResolver descubre los proveedores con java.util.ServiceLoader (META-INF/services), descarta los que declaran otra versión del contrato y solo admite modalidades presentes en mesa.modalidad. Ninguna clase fuera de reglas.plugins nombra un plug-in.

Configuración: cada tipo de mesa entrega ParametrosRegla (umbralSobrante, limitePuntos) al plug-in; cambiar ≤ 5 por < 5 o 101 por 51 es configuración, no código.

Incorporar una variante: (1) crear reglas.plugins.<variante> con ProveedorRegla y una regla que extienda ReglaBase; (2) registrarla en META-INF/services; (3) insertar la modalidad y sus tipos de mesa (migración Flyway); (4) pasar la suite de contrato y las fitness functions. Cero cambios en juego ni en reglas.nucleo.

## Consecuencias

- Positivas: cumple ESC-01 y ESC-02; las reglas son código puro y testeable; el orquestador solo conoce el contrato (Ley de Deméter); se conserva la latencia en proceso del monolito.
- Negativas: el contrato debe evolucionar con versión explícita; un plug-in defectuoso corre en la misma JVM que el núcleo; no hay carga en caliente en el MVP (evolución prevista: JAR de plug-ins en un directorio plugins/ cargado por el mismo ServiceLoader).

## Cumplimiento (Compliance)

- Gov04AislamientoMicrokernelTest (6 reglas ArchUnit) y RegistroPluginsTest (todo ProveedorRegla compilado está registrado y declara VERSION_CONTRATO).
- Gov02IndependenciaYCiclosTest.pluginsIndependientes: los plug-ins no dependen entre sí.
- ReglasDeCierreTest: el registro descubre NORMAL y APUNTADO sin nombrarlos; el umbral configurable en 4 valida el criterio estricto < 5 (ESC-02).
- Revisión de pull requests de nuevas modalidades: el diff no debe tocar juego/ ni reglas/nucleo/ (ESC-01).

## Notas

Estilos comparados en la sección 1.1. Referencia: Richards & Ford (2025), capítulos de estilos monolito modular y microkernel.

- Autor: Alejandro Castro (Arq. de Dominio y Tecnologías)
- Revisión: Revisado y aprobado por Julián Diaz (Arq. de Aplicaciones y Datos)
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
