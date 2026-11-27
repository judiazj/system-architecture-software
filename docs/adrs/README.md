# Registro de decisiones (ADR)

| ADR | Título | Estado |
| --- | --- | --- |
| [ADR-01](ADR-01-particionamiento-por-dominio.md) | Particionar la arquitectura por dominio en un monolito modular | Accepted (Entregable 1). Verificado por GOV-01, GOV-02, GOV-05. |
| [ADR-02](ADR-02-microkernel-de-reglas.md) | Desacoplar las reglas de victoria con un microkernel interno de plug-ins | Accepted (Entregable 1). Formalizado por ADR-03 y ADR-11. |
| [ADR-03](ADR-03-estilo-microkernel-y-extensibilidad.md) | Microkernel de reglas sobre un monolito modular, con extensión por SPI versionada | Accepted (Entregable 2). Empaquetado evolucionado en ADR-11. |
| [ADR-04](ADR-04-persistencia-relacional-postgresql.md) | Persistencia relacional centralizada en PostgreSQL 16, en 3FN y con libro de doble partida | Accepted (Entregable 2). Acumulado revisado en ADR-10. |
| [ADR-05](ADR-05-sincronizacion-llamadas-y-eventos.md) | Llamadas síncronas en proceso para comandos y eventos locales con outbox para reacciones | Accepted (Entregable 2). Complementado por ADR-09. |
| [ADR-09](ADR-09-eventos-envenenados-outbox-dlq.md) | Consumidores idempotentes, reintentos acotados y DLQ para el outbox | Accepted (Entregable 3). V4 + `ClasificadorErroresSql`. |
| [ADR-10](ADR-10-acumulado-materializado.md) | Acumulado de puntaje materializado en la transacción de liquidación | Accepted (Entregable 3). V4 + `VidaEntity` + triggers. |
| [ADR-11](ADR-11-despliegue-desacoplado-plugins.md) | Ciclo de despliegue de los plug-ins de reglas separado del artefacto de la plataforma | Accepted — Fase 1 MVP (Entregable 3). Multimódulo + `plugins/*.jar` + SHA-256. |

Decisiones complementarias: [ADR-06](complementarios/ADR-06-estado-de-mesa-en-nodo-dueno.md), [ADR-07](complementarios/ADR-07-tiempo-real-websocket-stomp.md), [ADR-08](complementarios/ADR-08-barajado-verificable.md).

Las decisiones iniciales de libro contable y outbox están consolidadas en ADR-04 y ADR-05.
