# Sistema Digital de Juego de Cartas y Micro-Apuestas

[![CI · Gobernanza Arquitectónica y Calidad](https://github.com/judiazj/system-architecture-software/actions/workflows/arquitectura.yml/badge.svg)](https://github.com/judiazj/system-architecture-software/actions/workflows/arquitectura.yml)

Aplicación web 100 % en línea para jugar el juego de cartas colombiano tradicional (**2 a 6 jugadores**, mazo de **108 cartas** con 2 barajas + 4 Jokers) con micro-apuestas en **USD ficticio (MVP)**, soportando las dos modalidades oficiales:

- **Juego Normal (Cierre Clásico 4-3-3):** ronda única; quien cierra válidamente (Toque, Perfecto o Empintado) gana la bolsa.
- **Juego Apuntado (51 / 101 puntos):** torneo multironda con acumulación de puntos, última oportunidad para rivales (`RD-22`), eliminaciones al alcanzar el límite, hasta 2 recompras (`RD-35`) y ganador por último jugador en pie (`RD-36`).

---

## Arquitectura

La solución implementa un **estilo híbrido: Monolito Modular particionado por dominio + Microkernel interno de reglas** (ADR-01 a ADR-11), con validación 100 % autoritativa en servidor:

- **Monolito modular y arquitectura hexagonal por módulo (ADR-01, GOV-01, GOV-05):** los módulos de negocio (`mesa`, `juego`, `reglas`, `puntuacion`, `billetera`, `transversal`, `web`) se organizan en capas estrictas `api` (puertos), `aplicacion`, `dominio` e `infra`. Toda dependencia de retorno entre módulos viaja como `EventoDominio` (ADR-05), formando un DAG libre de ciclos (`GOV-02`).
- **Microkernel desacoplado por SPI (ADR-02, ADR-03, ADR-11):** el contrato estable `reglas-api` (`ReglaJuego` v1 y `ProveedorRegla`) no depende de infraestructura (`GOV-04`). Los plug-ins (`reglas-plugin-clasica` y `reglas-plugin-apuntado`) se compilan como JAR externos en `backend/plugins/` y se cargan dinámicamente vía `URLClassLoader` + `ServiceLoader`. `plataforma-cartas.jar` nunca embebe clases de `reglas.plugins.*`.
- **Integridad financiera y persistencia relacional (ADR-04, ADR-09, ADR-10):** PostgreSQL 16 en 3FN con un esquema por módulo (`mesa`, `juego`, `puntuacion`, `billetera`, `auditoria`), libro contable de doble partida inmutable (trigger diferido $\Sigma = 0$, claves de idempotencia), tabla DLQ de outbox (`auditoria.evento_fallido`) y columna materializada `puntuacion.vida.acumulado`.
- **Seguridad, privacidad y tiempo real (ADR-07, ADR-08, ESC-06):** barajado verificable con `SecureRandom` + compromiso SHA-256, difusión por WebSocket + STOMP (`/ws`, `/topic/mesas/{idPartida}`, `/user/queue/errores`) y vistas estrictamente privadas por asiento (`VistaPrivadaMesa`).
- **Cliente web desacoplado (Ports & Adapters / DIP):** Next.js + Ant Design consume la API REST v1 a través de puertos segregados (`IMesaGateway`, `IJuegoGateway`, `IBilleteraGateway`, `IPuntuacionGateway`, `IReglasGateway`), sin duplicar reglas de validación en el cliente (`RD-19`, `RF20`).

---

## Tecnologías

| Capa | Tecnología | Rol |
|---|---|---|
| **Backend** | Java 21 (hilos virtuales), Spring Boot 4, Spring Modulith 2 | Monolito modular, orquestación de turnos, outbox de eventos |
| **Microkernel** | Java SPI (`ServiceLoader`, `URLClassLoader`) | Carga desacoplada de plug-ins de reglas (`NORMAL`, `APUNTADO`) |
| **API & Tiempo Real** | Spring WebMVC, Spring WebSocket + STOMP 1.2, OpenAPI 3 / Swagger UI (`springdoc`) | Endpoints REST `/api/v1/*`, canal `/ws` y documentación interactiva |
| **Base de Datos** | PostgreSQL 16.4, Flyway (`V1`–`V4`), H2 (perfil `dev`) | Persistencia transaccional ACID en 3FN y migraciones versionadas |
| **Estado Caliente** | Valkey 8 | Respaldo de estado de mesa, leases y Pub/Sub en despliegue |
| **Frontend** | Next.js 16 (App Router), React 19, TypeScript 5, Ant Design 6, Tailwind CSS 4, `@stomp/stompjs` | Lobby, tapete interactivo, declaración manual de cierre (`RD-19`) y panel Apuntado |
| **Pruebas & Gobernanza** | JUnit 5, ArchUnit + ASM (`GOV-01..07`), PMD 7 (`CC ≤ 10`), JaCoCo, Vitest, Testing Library, ESLint | Fitness functions automatizadas, métricas `Ca/Ce/I/A/D` y pruebas unitarias |
| **Infraestructura** | Docker, Docker Compose, GitHub Actions | Contenedorización reproducible y pipeline CI/CD full-stack |

---

## Estructura de carpetas

```text
.
├── .github/
│   └── workflows/
│       └── arquitectura.yml                 # Pipeline CI/CD (Backend + PostgreSQL V1-V4 + Frontend)
├── .env.example                             # Variables de entorno base para Docker Compose
├── docker-compose.yml                       # Servicios: postgres (16.4), valkey (8) y api (Spring Boot)
├── README.md
├── docs/
│   ├── adrs/                                # ADR-01 a ADR-11 en estado Accepted (formato Nygard)
│   ├── checklists/                          # Code-completion, Unit & Functional Testing y Software Release
│   ├── entregable-3/                        # Informe consolidado final (Word y PDF)
│   └── validacion/                          # 12 capturas reales del MVP, Swagger UI y CI/CD en verde
├── img/                                     # Diagramas UML renderizados (PNG 220 ppp y SVG)
├── modelos/
│   └── uml/                                 # Fuentes PlantUML (despliegue, secuencia, clases y quanta 100k)
├── backend/
│   ├── Dockerfile                           # Build multimódulo Maven + empaquetado de plugins/*.jar
│   ├── ESTRATEGIA-MVP-BACK.md               # Estrategia de commits, patrones SOLID y Swagger
│   ├── pom.xml                              # POM padre multimódulo (Java 21, Spring Boot 4, PMD, JaCoCo)
│   ├── config/pmd/ruleset.xml               # Reglas PMD: CC <= 10 y complejidad cognitiva <= 15
│   ├── reglas-api/                          # Contrato puro del microkernel (ReglaJuego, ProveedorRegla)
│   ├── reglas-plugin-clasica/               # Plug-in SPI externo: Juego Normal (Cierre Clásico 4-3-3)
│   ├── reglas-plugin-apuntado/              # Plug-in SPI externo: Juego Apuntado (51 / 101)
│   └── plataforma-cartas/                   # Aplicación principal Spring Boot + Spring Modulith
│       └── src/
│           ├── main/java/co/edu/unal/cartas/
│           │   ├── mesa/                    # TableSetup, SeatAdmission, SeatRevocation
│           │   ├── juego/                   # DeckManagement, TurnOrchestrator, TurnTimer, PlayerPresence
│           │   ├── reglas/                  # HandEvaluator, GameRuleResolver, ConditionClaimValidator
│           │   ├── puntuacion/              # RoundScoring, TournamentStanding, Rebuy
│           │   ├── billetera/               # WalletLedger, ConditionSettlement, FundsHold, PotPayout
│           │   ├── transversal/             # Eventos de dominio, GameJournal, TableEventBroadcaster
│           │   └── web/                     # Controladores REST v1, STOMP, DTOs, OpenAPI y errores
│           ├── main/resources/
│           │   ├── application.yml          # Configuración producción / PostgreSQL
│           │   ├── application-dev.yml      # Perfil desarrollo local (H2 en memoria)
│           │   └── db/migration/            # Migraciones Flyway V1__ a V4__
│           └── test/java/co/edu/unal/cartas/
│               ├── arquitectura/            # GOV-01..07, RegistroPluginsTest, ArchitectureMetricsTest
│               ├── fixtures/                # Violaciones deliberadas para autoverificación ArchUnit
│               └── unit/                    # Pruebas unitarias e integración del dominio y API
└── frontend/
    ├── package.json                         # Scripts dev, build, lint, lint:arch, test
    ├── next.config.ts                       # Configuración Next.js 16 + Turbopack
    ├── vitest.config.ts                     # Configuración Vitest + jsdom
    ├── scripts/check-architecture.mjs       # Fitness functions frontend (FE-GOV-01, FE-GOV-02)
    └── src/
        ├── app/                             # App Router: Lobby (/) y Mesa en vivo (/mesa/[idPartida])
        ├── components/                      # Providers Ant Design, Layout, Cards, Lobby y Table Arena
        ├── hooks/                           # usePlayerSession, useWallet, useTableSession, useCloseBuilder
        ├── lib/
        │   ├── api/                         # Ports & Adapters HTTP REST v1 + apiRegistry
        │   ├── domain/                      # Parser visual de cartas, catálogo de condiciones y errores
        │   └── realtime/                    # Adaptador WebSocket STOMP 1.2 (StompMesaClient)
        ├── test/setup.ts                    # Setup Testing Library + polyfills Ant Design
        └── types/                           # DTOs TypeScript espejo de los contratos Java
```

---

## Prerrequisitos

- **Java 21 (JDK)** y **Maven 3.9+** *(solo si ejecutas el backend fuera de Docker)*
- **Node.js 22+** (recomendado 24) y **npm 10+** *(para el frontend)*
- **Docker** y **Docker Compose** *(recomendado para levantar PostgreSQL 16 + Valkey 8 + Backend)*

---

## Cómo levantar el proyecto

### Opción 1 · Stack completo recomendado (PostgreSQL 16 + Valkey 8 + Backend en Docker + Frontend local)

1. **Crear el archivo de variables de entorno:**

   ```bash
   cp .env.example .env
   ```

2. **Levantar base de datos (PostgreSQL 16), Valkey 8 y Backend API:**

   ```bash
   docker compose up -d --build
   docker compose ps
   ```

   Flyway aplicará automáticamente las migraciones `V1` a `V4` sobre PostgreSQL 16 (5 esquemas, 108 cartas, 21 condiciones y catálogo de mesas) y cargará los plug-ins externos desde `/app/plugins`.

3. **Levantar el Frontend (en otra terminal):**

   ```bash
   cd frontend
   npm ci
   npm run dev
   ```

---

### Opción 2 · Modo desarrollo rápido sin Docker (Backend con perfil `dev` en memoria + Frontend)

Ideal para pruebas rápidas cuando no se tiene Docker activo (usa H2 en memoria y repositorios locales):

1. **Compilar y levantar el Backend:**

   ```bash
   cd backend
   mvn -B install
   java -jar plataforma-cartas/target/plataforma-cartas-0.1.0-SNAPSHOT.jar --spring.profiles.active=dev
   ```

2. **Levantar el Frontend:**

   ```bash
   cd frontend
   npm ci
   npm run dev
   ```

---

### Opción 3 · Solo Base de Datos en Docker + Backend y Frontend locales

Si deseas ejecutar el backend desde tu IDE o consola conectado a PostgreSQL 16 real:

```bash
cp .env.example .env
docker compose up -d postgres valkey
```

Luego, en `backend/`:

```bash
mvn -B install
java -jar plataforma-cartas/target/plataforma-cartas-0.1.0-SNAPSHOT.jar
```

*(Por defecto se conecta a `jdbc:postgresql://localhost:5432/cartas` con `postgres/postgres` y expone el puerto `8080`.)*

---

### Variables de entorno del Frontend (opcionales)

Si el backend corre en otro host o puerto, crea `frontend/.env.local`:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
NEXT_PUBLIC_WS_URL=ws://localhost:8080/ws
```

---

## Puntos de acceso

| Servicio | URL |
|---|---|
| **Frontend Web (Ant Design)** | http://localhost:3000 |
| **Backend API REST v1** | http://localhost:8080/api/v1/mesas/tipos |
| **Swagger UI (OpenAPI 3)** | http://localhost:8080/swagger-ui.html |
| **OpenAPI JSON** | http://localhost:8080/v3/api-docs |
| **WebSocket STOMP** | `ws://localhost:8080/ws` |
| **Healthcheck Actuator** | http://localhost:8080/actuator/health |

### Flujo rápido de demostración
1. Abre **http://localhost:3000**, selecciona un perfil y haz clic en **`+$100 USD`** para acreditar saldo ficticio idempotente (`RD-05`).
2. Crea una sala en **Normal básica (Clásica 4-3-3)** o **Apuntado a 101** desde el catálogo (`RD-37`).
3. Siéntate en un asiento y utiliza **`Sentar jugador demo (auto-fondeo)`** (o abre otra pestaña con otro perfil) para reunir de 2 a 6 jugadores.
4. Pulsa **`Iniciar Ronda`**: se barajan las 108 cartas con compromiso SHA-256 (`ADR-08`), se expone el Retrato y cada asiento ve únicamente su mano privada (`ESC-06`).
5. Ejecuta turnos (robar, tomar descarte, jalar Retrato, reclamar condiciones) y usa **`Declarar Cierre`** para organizar agrupaciones/sueltas y validar en seco (`dry-run`) contra el motor de reglas (`RD-19`, `RF20`).

---

## Pruebas, métricas y gobernanza CI/CD

### Backend (Java 21 · Maven)

```bash
cd backend
mvn -B install
```

Ejecuta en una sola corrida:
- Pruebas unitarias y de integración (`JUnit 5`).
- Fitness functions **ArchUnit** (`GOV-01` a `GOV-07`, `RegistroPluginsTest` y `AutoverificacionFitnessFunctionsTest`).
- Métricas estructurales de Robert C. Martin (`ArchitectureMetricsTest` → genera `plataforma-cartas/target/architecture-metrics.csv` con `Ca`, `Ce`, `I`, `A` y `D`).
- Análisis estático **PMD 7** (`CC ≤ 10`, complejidad cognitiva `≤ 15`).
- Cobertura **JaCoCo** (`plataforma-cartas/target/site/jacoco/`).

### Frontend (Next.js · Vitest)

```bash
cd frontend
npm run lint        # ESLint
npm run lint:arch   # Fitness functions frontend (FE-GOV-01 DIP, FE-GOV-02 dominio puro)
npm test            # 28 pruebas unitarias con Vitest + React Testing Library
npm run build       # Verificación TypeScript estricta + build de producción Next.js
```

### Pipeline de GitHub Actions

El workflow [`.github/workflows/arquitectura.yml`](.github/workflows/arquitectura.yml) corre automáticamente en `push`, `pull_request` y bajo demanda (`workflow_dispatch`) mediante **3 jobs en paralelo**:

1. **`backend-gobernanza-calidad`:** compilación multimódulo, pruebas JUnit 5, ArchUnit (`GOV-01..07`), métricas `Ca/Ce/I/A/D`, PMD, JaCoCo, inspección del JAR (`ADR-11`) y publicación de `reportes-backend`.
2. **`db-migraciones-postgresql`:** aplica `V1`–`V4` sobre un servicio real `postgres:16.4-alpine` y verifica esquemas, catálogos (`108` cartas, `21` condiciones), DLQ (`ADR-09`) y columna materializada (`ADR-10`).
3. **`frontend-calidad-pruebas`:** `npm ci`, `eslint`, `lint:arch`, Vitest con reporte JUnit (`reportes-frontend`) y `next build`.
