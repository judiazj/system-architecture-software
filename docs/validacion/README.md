# Evidencias de Verificación Funcional y CI/CD

Esta carpeta almacena las **12 capturas reales** que evidencian la operación de extremo a extremo del MVP (backend Spring Boot 4 + microkernel SPI + STOMP + frontend Next.js 16 + Swagger UI) y la ejecución exitosa del pipeline de gobernanza arquitectónica en GitHub Actions.

## Inventario de capturas (`evidencias/capturas/`)

| Archivo | Evidencia documentada |
| --- | --- |
| `01-lobby-inicial.png` | Lobby inicial con plug-ins SPI activos (`NORMAL`, `APUNTADO`), billetera USD ficticio y catálogo de 4 tipos de mesa (`RD-37`). |
| `02-billetera-fondeada.png` | Fondeo ficticio idempotente (+$100 USD) con actualización inmediata del saldo disponible y colchón congelado (`RD-05`, `ADR-04`). |
| `03-sala-espera-clasica.png` | Sala de espera `NORMAL-BASICA` con 3 jugadores sentados (`#1`–`#3`), estado `STOMP: CONECTADO` y tabla de tokens en tiempo real. |
| `04-ronda-clasica-en-juego.png` | Ronda Clásica en curso: mazo (76 cartas), Retrato `7♥`, gemela comodín (`7♥#1`), hash SHA-256 (`ADR-08`), temporizador y mano privada (`ESC-06`). |
| `05-turno-activo-despues-de-robar.png` | Turno activo tras robar del mazo (75 cartas, `versionTurno: v2`) con selección de descarte y acciones habilitadas. |
| `06-modal-reclamo-condiciones.png` | Modal de reclamo manual de condición de ronda (`Terna Rusa`, 1 token, solo cartas naturales, `RD-25`) validado en servidor. |
| `07-modal-declaracion-cierre-dryrun.png` | Declaración de cierre inválido bloqueada sin penalización (`RD-19`) con retroalimentación explícita sobre incumplimiento de `RD-16` / `RD-17`. |
| `08-mesa-apuntado-101-clasificacion.png` | Mesa `APUNTADO-101` en juego con Retrato `J♥`, compromiso SHA-256, clasificación (`0 / 101`), vida activa y límite de recompras (`0/2`). |
| `09-backend-swagger-ui.png` | Documentación interactiva OpenAPI 3.1 / Swagger UI (`/swagger-ui.html`) con los 5 controladores REST v1 (`Billetera`, `Juego`, `Mesas`, `Puntuación`, `Reglas`). |
| `10-jobs.png` | Ejecución `#5` en verde del workflow `CI · Gobernanza Arquitectónica y Calidad` (`arquitectura.yml`, commit `1866a29`, 45 s, 3 jobs en verde). |
| `11-Step-Summary-1.png` | GitHub Step Summary del job Backend: `GOV-01..07`, PMD, ADR-11, tabla de métricas `Ca/Ce/I/A/D` y cobertura JaCoCo. |
| `12-Step-Summary-2.png` | GitHub Step Summary de los jobs Base de Datos (PostgreSQL 16.4, Flyway V1–V4, ADR-09/10/11) y Frontend (ESLint, `FE-GOV-01/02`, Vitest, Next.js 16 build). |
