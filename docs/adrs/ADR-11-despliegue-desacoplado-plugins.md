# ADR-11: Ciclo de despliegue de los plug-ins de reglas separado del artefacto de la plataforma

## Estado

Accepted — Fase 1 implementada en el MVP (Entregable 3). Modifica ADR-03 en el empaquetado de los plug-ins; el contrato `ReglaJuego` v1, `ProveedorRegla` y `GOV-04` se mantienen intactos. Implementado en el proyecto multimódulo (`reglas-api`, `reglas-plugin-clasica`, `reglas-plugin-apuntado`, `plataforma-cartas`), `GameRuleResolver` (`URLClassLoader` + SHA-256), `RegistroPluginsTest` e inspección del JAR en el job `backend-gobernanza-calidad`. Fase 2 (recarga en caliente sin reinicio) queda proyectada para producción.

## Contexto

ADR-03 empaqueta los plug-ins dentro de `plataforma-cartas.jar` y los descubre con `ServiceLoader` al arrancar. Su propia sección de consecuencias anotaba la evolución prevista: "JAR de plug-ins en un directorio plugins/ cargado por el mismo ServiceLoader". Mientras tanto, corregir una regla exige recompilar y redesplegar todo el monolito, y la extensibilidad del microkernel (Top 1) queda limitada al tiempo de compilación.

Fuerzas: Extensibilidad / Configurabilidad (Top 1); disponibilidad durante el despliegue; seguridad (un plug-in es código que corre en la misma JVM); las partidas en curso no pueden cambiar de reglas a mitad de juego; factibilidad del MVP.

Alternativas:
1. Mantener los plug-ins dentro del JAR (ADR-03).
2. Un JAR por plug-in en un directorio externo `plugins/`, cargado al arrancar con un `URLClassLoader` y `ServiceLoader.load(ProveedorRegla.class, cargador)`; se publica un plug-in nuevo con un reinicio escalonado de las réplicas, sin recompilar la plataforma.
3. Alternativa 2 más recarga en caliente: un classloader por versión de plug-in, el registro indexado por (modalidad, versión) y las partidas nuevas usan la versión más reciente compatible.
4. Un framework de plug-ins (OSGi, PF4J).
5. Las reglas como servicio remoto (llamada de red en el camino crítico del turno).

## Decisión

Se adopta la alternativa 3 como diseño de producción, en dos fases.

1. **Separación del ciclo de construcción.** El contrato `reglas.api` se publica como artefacto propio (`reglas-api`). Cada plug-in es un módulo Maven aparte (`reglas-plugin-clasica`, `reglas-plugin-apuntado`) que solo depende de `reglas-api`. `plataforma-cartas.jar` ya no contiene clases de `reglas.plugins`.
2. **Fase 1 (MVP): carga desde directorio externo al arrancar.** `GameRuleResolver` crea un classloader hijo por JAR del directorio configurado (`cartas.reglas.directorio-plugins`, por defecto `plugins/`) y conserva la verificación de `VERSION_CONTRATO`. Antes de cargar un JAR compara su SHA-256 con la lista permitida registrada en `mesa.modalidad`. En Kubernetes el directorio es un volumen.
3. **Fase 2 (producción): recarga en caliente.** El registro mantiene las versiones activas por modalidad. Una partida queda fijada a la versión de plug-in con la que se creó (columna de versión en `mesa.partida`) hasta terminar. Las partidas nuevas usan la versión más reciente. Un classloader se libera cuando ninguna partida lo usa.
4. **Sin cambios en el núcleo.** Ninguna clase fuera de los plug-ins nombra un plug-in (GOV-04); agregar una variante sigue siendo cero cambios en `juego` y `reglas.nucleo`.

## Consecuencias

- Positivas: una corrección de reglas se publica sin recompilar ni redesplegar la plataforma; cada plug-in tiene su propio versionado y pipeline; la fase 2 elimina el reinicio y protege a las partidas en curso; la verificación por SHA-256 impide cargar JARs no autorizados.
- Negativas: el proyecto pasa a ser multimódulo; los classloaders traen riesgo de fugas de memoria y de conflictos de versiones de dependencias, mitigado porque los plug-ins solo pueden depender de `reglas-api` y de `java.*` (GOV-04); un plug-in defectuoso sigue corriendo en la misma JVM (sin aislamiento de proceso); la fase 1 todavía requiere reinicio escalonado.

## Cumplimiento (Compliance)

- GOV-04 se mantiene sin cambios (6 reglas ArchUnit) y se ejecuta sobre cada módulo de plug-in.
- Nueva verificación de artefacto en el pipeline: `plataforma-cartas.jar` no contiene entradas `co/edu/unal/cartas/reglas/plugins/**`.
- `RegistroPluginsTest` ampliado: carga los JAR desde un directorio temporal, rechaza un JAR con versión de contrato distinta y uno con SHA-256 no registrado.
- Fase 2: prueba de integración que publica una versión nueva de un plug-in con una partida en curso y verifica que esa partida conserva la versión anterior.

## Notas

Diagrama de despliegue en `modelos/uml/despliegue-mvp.puml` (artefactos `plugins/*.jar`). Evoluciona ADR-03 en el empaquetado de plug-ins.

- Autor: Alejandro Castro (Arq. de Dominio y Tecnologías)
- Revisión: Revisado y aprobado por Julián Diaz (Arq. de Aplicaciones y Datos)
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
