# Estrategia de Separación de Features del MVP — Backend

Este documento define la estrategia de descomposición incremental, ramificación y commits atómicos para el backend del **Sistema Digital de Cartas y Micro-Apuestas** (Juego Normal Clásico 4-3-3 y Apuntado 51/101), alineada con los Entregables 1, 2 y 3 (ADR-01 a ADR-11, GOV-01 a GOV-07).

---

## 1. Principios de separación del MVP

1. **Particionamiento por dominio (ADR-01):** cada feature corresponde a un módulo o capacidad acotada (`reglas-api`, `reglas-plugin-*`, `transversal`, `billetera`, `mesa`, `puntuacion`, `juego`, `web`).
2. **Desacoplamiento físico del microkernel (ADR-02, ADR-03, ADR-11):** los plug-ins de modalidad se compilan en artefactos independientes (`reglas-plugin-clasica`, `reglas-plugin-apuntado`) y se copian al directorio externo `plugins/`. `plataforma-cartas.jar` nunca contiene clases `reglas.plugins.*`.
3. **Arquitectura Hexagonal por módulo (GOV-01, GOV-05):** dentro de cada módulo se separan estrictamente `api` (puertos y DTOs publicados), `aplicacion` (casos de uso y orquestadores), `dominio` (reglas puras e invariantes) e `infra` (persistencia JPA, adaptadores en memoria/Valkey).
4. **Cero ciclos entre módulos (GOV-02):** las llamadas síncronas respetan el grafo acíclico dirigido:
   `web → {mesa, juego, puntuacion, billetera, reglas, transversal}`, `juego → {reglas, mesa, transversal}`, `puntuacion → {reglas, billetera, transversal}`, `mesa → {billetera, transversal}`, `billetera → {transversal}`. Toda comunicación de retorno viaja como `EventoDominio` (ADR-05).
5. **Verificación continua en cada slice:** cada feature compila y pasa las pruebas unitarias, fitness functions de ArchUnit (`GOV-01..GOV-07`) y análisis de complejidad ciclomática (`CC ≤ 10`, PMD 7).

---

## 2. Estrategia de ramas y commits ordenados (Conventional Commits)

Se recomienda trabajar sobre una rama integradora `feature/mvp-backend` (o sub-ramas cortas por slice fusionadas con `--no-ff` o *squash* ordenado) con la siguiente secuencia de commits atómicos:

| Orden | Rama sugerida | Commit atómico | Alcance y trazabilidad |
|---|---|---|---|
| **1** | `feat/back-01-microkernel-api` | `feat(reglas-api): define versioned microkernel contract and domain value objects` | `ReglaJuego` (v1), `ReglaBase`, `ProveedorRegla`, `Carta`, `DeclaracionCierre`, `CodigoCondicion` alineado con V3 (D1), `ParametrosRegla` 0..5 (D2). |
| **2** | `feat/back-02-reglas-plugins` | `feat(reglas-plugins): implement decoupled clasica and apuntado SPI plugins` | `reglas-plugin-clasica` (`NORMAL`) y `reglas-plugin-apuntado` (`APUNTADO` 51/101), encapsulamiento package-private y `META-INF/services` (ADR-11). |
| **3** | `feat/back-03-db-migrations` | `feat(db): add Flyway V1-V4 migrations for 3FN schema, DLQ, and materialized score` | V1–V3 del E2 + V4 (ADR-09 DLQ, ADR-10 `vida.acumulado` + trigger, ADR-11 `sha256_plugin`). |
| **4** | `feat/back-04-transversal` | `feat(transversal): implement domain events, SQL error classifier, journal, and broadcaster` | `EventoDominio` (sealed), `PublicadorEventosSpring`, `ClasificadorErroresSql` (ADR-09), `GameJournal`, `TableEventBroadcaster` (ESC-06). |
| **5** | `feat/back-05-reglas-nucleo` | `feat(reglas): implement hand evaluator, external JAR loader, conditions, and tie-breaker` | `HandEvaluator`, validadores atómicos (`CC ≤ 10`), `GameRuleResolver` (URLClassLoader + SHA-256), `ConditionClaimValidator`, `ConditionTieBreaker`, `ConditionAward`. |
| **6** | `feat/back-06-billetera` | `feat(billetera): implement double-entry ledger, pairwise settlement, funds hold, and pot payout` | `Dinero`, `TransaccionContable` (Σ=0), `ConditionSettlement` (RD-38), `WalletLedger`, `FundsHold` (RD-40/43), `PotPayout` (5% rake RD-39), `ExpressTopUp` (RD-42), `SolvencyGuard` (RD-41), `RoundSettlementOrchestrator` (D11), `ConsultaSaldo` (D8). |
| **7** | `feat/back-07-mesa-puntuacion` | `feat(mesa-puntuacion): implement table setup, seat admission/revocation, scoring, and rebuy` | `TableSetup` (RD-37), `SeatAdmission` (G1), `SeatRevocation` (RD-15), `RoundScoring`, `TournamentStanding` (RD-34/36), `Rebuy` (RD-35). |
| **8** | `feat/back-08-motor-juego` | `feat(juego): implement verifiable deck, hot table state, turn orchestrator, timer, and presence` | `DeckManagement` (`SecureRandom` + SHA-256, ADR-08), `EstadoMesa` (propiedad de cartas D3 + `versionTurno`), `TurnOrchestrator`, `TurnTimer`, `PlayerPresence`. |
| **9** | `feat/back-09-web-swagger-tests` | `feat(web): expose REST v1 APIs, STOMP WebSocket, OpenAPI/Swagger UI, and governance tests` | Controladores REST + STOMP, `OpenApiConfig` (Swagger UI en `/swagger-ui.html`), `GlobalExceptionHandler`, perfiles `dev`/`prod`, `docker-compose.yml`, ArchUnit `GOV-01..07` + JUnit 5 (`TF-01..12`). |

---

## 3. Mapa de Patrones de Diseño, SOLID y Clean Code

| Patrón / Práctica | Aplicación concreta en el código | Beneficio arquitectónico |
|---|---|---|
| **Microkernel + SPI** | `ProveedorRegla`, `GameRuleResolver` con `URLClassLoader` | Nuevas modalidades con 0 cambios en el núcleo (ESC-01, ADR-11) |
| **Template Method** | `ReglaBase.validarCierre` (`final`) | Orden inmutable de validación en todas las variantes |
| **Strategy (Map)** | `ConditionClaimValidator` (`EnumMap<CodigoCondicion, ...>`) | Evita cadenas `if/switch`, mantiene `CC ≤ 10` (GOV-03) |
| **Composite Validator + Facade** | `HandEvaluator`, `ValidadorAgrupaciones`, `ValidadorEscalera`, `ValidadorGrupoMismoValor` | Validadores pequeños, puros y reutilizables (SRP) |
| **Ports & Adapters (Hexagonal)** | Paquetes `api`, `aplicacion`, `dominio`, `infra` en cada módulo | Inversion de dependencias (DIP) y aislamiento verificable (GOV-01, GOV-05) |
| **Double-Entry Ledger + Value Object** | `Dinero` (`BigDecimal` `HALF_EVEN`), `TransaccionContable` (Σ=0) | Integridad financiera exacta e idempotencia (ADR-04, CC-02) |
| **Observer / Domain Events** | `EventoDominio` (`sealed`), `IDomainEventPublisher` | Cero ciclos entre módulos y trazabilidad en `GameJournal` (ADR-05) |
| **Command / Optimistic Locking** | `ITableCommands` + `versionTurno` en `EstadoMesa` | Control de connascence de tiempo y doble clic (CC-04) |
| **Global Exception Handler** | `GlobalExceptionHandler` (`@RestControllerAdvice` + RFC 7807) | Mensajes en español accionables sin fugas internas (CC-07, RD-19) |

---

## 4. Documentación API (Swagger / OpenAPI 3)

Una vez levantado el backend (`spring.profiles.active=dev` o con `docker compose up`):

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Especificación OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Especificación OpenAPI YAML:** `http://localhost:8080/v3/api-docs.yaml`
- **Endpoint WebSocket STOMP:** `ws://localhost:8080/ws` (prefijo de aplicación `/app`, suscripción privada `/user/queue/mesa` y `/user/queue/errores`, difusión pública `/topic/mesas/{idPartida}`).
