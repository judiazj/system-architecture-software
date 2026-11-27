# ADR-02: Desacoplar las reglas de victoria con un microkernel interno de plug-ins

## Estado

Accepted (Entregable 1). El mecanismo de extensión se formaliza en ADR-03.

## Contexto

Juego Normal (Cierre Clásico) y Apuntado (51/101) comparten la geometría de cierre, pero difieren en puntaje, fin de partida y recompras; deben soportarse variantes futuras (4-3-3 estricta, umbral < 5).

Alternativas: condicionales en el núcleo; Strategy en el monolito; microkernel completo con carga en caliente; motor externo (Drools); un microservicio por modalidad.

## Decisión

Microkernel interno al módulo Reglas: núcleo = ciclo de juego + HandEvaluatorComponent; plug-ins = implementaciones de ReglaJuego (ReglaClasicaCuartaTerna, ReglaApuntado) registradas en GameRuleResolver y elegidas por el tipo de mesa.

## Consecuencias

- Positivas: las modalidades nuevas son hojas inestables (I = 1) sin impacto en el núcleo; las reglas se prueban sin infraestructura.
- Negativas: el contrato ReglaJuego debe versionarse; no hay carga en caliente en el MVP.

## Cumplimiento (Compliance)

- Gov04AislamientoMicrokernelTest.nadieConocePlugins: ninguna clase fuera de reglas.plugins depende de un plug-in.
- Gov04AislamientoMicrokernelTest.orquestadorSoloContrato: el paquete juego no depende de reglas.nucleo, reglas.plugins ni reglas.condiciones; solo de reglas.api.
- Gov04AislamientoMicrokernelTest.pluginsSoloContrato y pluginsEncapsulados: un plug-in solo depende de reglas.api y su lógica interna no es pública.
- AutoverificacionFitnessFunctionsTest.gov04 demuestra que las reglas fallan ante un orquestador que instancia un plug-in.
- Gov03ComplejidadCiclomaticaTest: CC ≤ 10 en validadores y evaluadores.

## Notas

El cumplimiento se verifica automáticamente mediante pruebas de ArchUnit en CI.

- Autor: Alejandro Castro (Arq. de Dominio y Tecnologías)
- Revisión: Revisado y aprobado por Julián Diaz (Arq. de Aplicaciones y Datos)
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
