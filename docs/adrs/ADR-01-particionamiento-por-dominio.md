# ADR-01: Particionar la arquitectura por dominio en un monolito modular

## Estado

Accepted (Entregable 1). Refinado por ADR-03.

## Contexto

Hay que elegir el particionamiento de primer nivel (Richards & Ford, 2025, cap. 9). Fuerzas: variabilidad de reglas (Top 1), latencia < 200 ms p95 (Top 2), 1.000 mesas × 6 jugadores (Top 3), equipo académico con plazo corto y solo software libre.

Alternativas: (1) capas técnicas (controladores, servicios, repositorios); (2) microservicios por dominio; (3) monolito modular particionado por dominio.

## Decisión

Monolito modular particionado por dominio (Mesa, Juego, Reglas, Puntuación, Billetera, Transversal) con Spring Modulith, desplegado como réplicas idénticas, con un esquema de PostgreSQL por módulo y puertos y adaptadores dentro de cada módulo.

## Consecuencias

- Positivas: el cambio de reglas queda aislado en un módulo, las llamadas son en proceso y la liquidación usa transacciones locales; Billetera es la primera candidata a extraerse.
- Negativas: todo escala como una unidad y la base compartida tienta a acoplar módulos por tablas (se mitiga con esquema por módulo y GOV-05).

## Cumplimiento (Compliance)

- Gov02IndependenciaYCiclosTest.modulosSinCiclos (sin ciclos entre módulos).
- Gov05a07EncapsulamientoTest: cada módulo solo se usa por su paquete api.
- Gov01AislamientoCapasTest.capasDentroDeCadaModulo (puertos y adaptadores).

## Notas

Compliance actualizado en el Entregable 2 con pruebas ejecutables.

- Autor: Alejandro Castro (Arq. de Dominio y Tecnologías)
- Revisión: Revisado y aprobado por Julián Diaz (Arq. de Aplicaciones y Datos)
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
