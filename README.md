# Sistema Digital de Cartas y Micro-Apuestas

Aplicación web 100 % en línea para jugar el juego de cartas colombiano tradicional (2 a 6 jugadores) con micro-apuestas en USD ficticio (MVP), en sus modalidades **Juego Normal (Cierre Clásico 4-3-3)** y **Juego Apuntado a 51 / 101 puntos**.

## Arquitectura

- **Estilo:** Monolito modular particionado por dominio (`mesa`, `juego`, `reglas`, `puntuacion`, `billetera`, `transversal`, `web`) + **Microkernel interno** con plug-ins externos SPI en `plugins/*.jar` (ADR-01, ADR-02, ADR-03, ADR-11).
- **Backend:** Java 21 (hilos virtuales), Spring Boot 4, Spring Modulith, WebSocket + STOMP, PostgreSQL 16 + Flyway (V1–V4), OpenAPI 3 / Swagger UI (`springdoc-openapi`).
- **Frontend:** Next.js + React + TypeScript (`frontend/`).
- **Gobernanza arquitectónica:** Fitness functions ArchUnit + ASM (`GOV-01` a `GOV-07`), PMD 7 (`CC ≤ 10`, complejidad cognitiva ≤ 15) y JaCoCo.

Consulta la estrategia de separación por features del backend en [`backend/ESTRATEGIA-MVP-BACK.md`](backend/ESTRATEGIA-MVP-BACK.md).

## Ejecución rápida del Backend MVP

### 1. Modo desarrollo local (sin PostgreSQL ni Docker)

```bash
cd backend
mvn -B install
java -jar plataforma-cartas/target/plataforma-cartas-0.1.0-SNAPSHOT.jar --spring.profiles.active=dev
```

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs
- **WebSocket STOMP:** `ws://localhost:8080/ws`
- **Healthcheck:** http://localhost:8080/actuator/health

### 2. Con Docker Compose (PostgreSQL 16 + Valkey 8 + API)

```bash
cp .env.example .env
docker compose up -d --build
docker compose ps
```

### 3. Ejecutar pruebas, fitness functions y análisis estático

```bash
cd backend
mvn -B verify
```
