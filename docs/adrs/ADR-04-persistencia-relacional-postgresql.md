# ADR-04: Persistencia relacional centralizada en PostgreSQL 16, en 3FN y con libro de doble partida

## Estado

Accepted. Consolida la decisión del libro contable de doble partida y es complementado por ADR-10 (Accepted), que materializa el acumulado en `puntuacion.vida` manteniendo los saldos como vistas.

## Contexto

El sistema guarda partidas multironda acumulativas (relación 1:N partida → ronda hasta 51/101), dinero con exigencia de cero transacciones perdidas o duplicadas, condiciones que se pagan una sola vez por ronda y el diario de eventos para reconstruir mesas. Varias réplicas escriben a la vez.

Alternativas: (1) PostgreSQL centralizado relacional; (2) base embebida (SQLite) por nodo; (3) base documental (MongoDB) con la partida como agregado embebido; (4) contrato inteligente en Solidity (descartado en el Entregable 1).

## Decisión

PostgreSQL 16 centralizado (primario + réplica síncrona), con un esquema por módulo (mesa, juego, puntuacion, billetera, auditoria), modelo en 3FN y migraciones versionadas con Flyway (db/migration/V1 a V3).

El dinero vive en un libro de doble partida solo de inserción: billetera.transaccion_contable (clave de idempotencia UNIQUE) y billetera.linea_contable; un trigger diferido exige Σ = 0 al COMMIT y otro prohíbe UPDATE y DELETE. Los saldos y acumulados son vistas, no columnas.

JSONB solo para la carga opaca de auditoria.evento_partida. Valkey guarda estado caliente e instantáneas, nunca datos de verdad.

## Consecuencias

- Positivas: atomicidad ACID entre puntaje, liquidación y estado de ronda; integridad declarativa (PK, FK, CHECK, índices parciales); consultas de auditoría con SQL estándar.
- Negativas: un primario único limita las escrituras (estimado ≈ 6 cierres de ronda/s con 1.000 mesas, muy por debajo del límite); hay que mantener el mapeo objeto-relacional y las migraciones; la réplica síncrona añade latencia de escritura.

## Cumplimiento (Compliance)

- Job `db-migraciones-postgresql` en CI (`.github/workflows/arquitectura.yml`) sobre PostgreSQL 16.4: aplica `V1`–`V4` y verifica los 5 esquemas por módulo, las 108 cartas físicas (RD-02), las 21 condiciones (D1), el catálogo de mesas (RD-37), la DLQ (`ADR-09`) y el acumulado materializado (`ADR-10`).
- Gov05a07EncapsulamientoTest.billeteraSoloPorApi: ningún módulo accede a billetera.infra.
- Gov04AislamientoMicrokernelTest.reglasSinInfraestructura: el módulo Reglas no importa JPA.
- Consulta nocturna de invariante: SELECT id_transaccion FROM billetera.linea_contable GROUP BY 1 HAVING SUM(monto) <> 0 debe devolver 0 filas.

## Notas

Topología y trade-offs en la sección 2.1; modelo E-R en 2.2; mapeo en 2.3; transaccionalidad en 2.4.

- Autor: Julián Diaz (Arq. de Aplicaciones y Datos)
- Revisión: Revisado y aprobado por Alejandro Castro (Arq. de Dominio y Tecnologías)
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
