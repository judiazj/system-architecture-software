# Developer Code-Completion Checklist

Verificada antes del cierre del MVP sobre el repositorio `judiazj/system-architecture-software`.

| ID | Ítem | Evidencia verificada | ✔ |
| --- | --- | --- | --- |
| CC-01 | No hay excepciones absorbidas: ningún `catch` vacío ni que solo registre, en especial en listeners de eventos (ADR-09). | `ClasificadorErroresSql` + `ClasificadorErroresSqlTest` + `GlobalExceptionHandler` | ✔ |
| CC-02 | Todo monto usa `Dinero` / `BigDecimal` y pasa por el libro de doble partida; no hay `double` ni columnas de saldo (ADR-04). | `Dinero` (`BigDecimal`, escala 2, `HALF_EVEN`), `TransaccionContable` (`Σ = 0`), `BilleteraYLiquidacionTest` | ✔ |
| CC-03 | Toda escritura contable nueva tiene clave de idempotencia determinista. | Claves `ingreso:*`, `liquidacion:*`, `recompra:*`, `recarga_mesa:*`, `pago_bolsa:*`, `liberacion:*` | ✔ |
| CC-04 | Todo comando de turno nuevo recibe y verifica `versionTurno` (connascence de tiempo). | `EstadoMesa.esTurnoVigente`, `TurnOrchestrator`, probado en `TurnOrchestratorTest` | ✔ |
| CC-05 | Ninguna vista enviada a un asiento contiene cartas de otro jugador (ESC-06, R08). | `VistaPrivadaMesa` + `TurnOrchestratorTest` (sin solapamiento entre manos de asientos) | ✔ |
| CC-06 | Nombres del lenguaje del dominio (Mazo, PozoDescarte, Bolsa, Retrato) y referencia a la RD en el Javadoc de cada regla. | Revisión en `reglas-api`, `juego`, `billetera`, `mesa`, `puntuacion` | ✔ |
| CC-07 | Mensajes de rechazo al jugador en español, accionables y sin detalles internos (RD-19 / diagnóstico en UI). | `GlobalExceptionHandler`, `ResultadoComando`, `errorFormatter.ts` + `errorFormatter.test.ts` | ✔ |
| CC-08 | Tabla nueva = migración Flyway nueva en el esquema del módulo dueño y validada sobre PostgreSQL 16 real. | `V4__outbox_dlq_y_acumulado_materializado.sql` + job `db-migraciones-postgresql` | ✔ |
| CC-09 | Los logs no incluyen JWT, sal del barajado ni manos de los jugadores. | Revisión de `DeckManagement`, `TurnOrchestrator` y controladores `web` | ✔ |
| CC-10 | Sin `TODO` ni `FIXME` sin issue enlazado. | Búsqueda limpia en `backend/` y `frontend/src/` | ✔ |

Fuera de esta lista porque el pipeline CI (`.github/workflows/arquitectura.yml`) ya lo verifica automáticamente en cada push: capas y persistencia en la UI (`GOV-01`, `FE-GOV-01`), ciclos (`GOV-02`), `CC ≤ 10` (`GOV-03` + PMD 7), aislamiento del microkernel (`GOV-04` + ADR-11 JAR check), acceso por `api` (`GOV-05`), prohibición de `java.util.Random` (`GOV-06`), prohibición de `*Manager` (`GOV-07`) y pureza del dominio UI (`FE-GOV-02`).
