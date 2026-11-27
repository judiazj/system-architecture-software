# ADR-06: Mantener el estado de mesa en el nodo dueño con respaldo en Valkey

## Estado

Accepted. Renumerado desde ADR-04 al consolidar la serie principal ADR-01 a ADR-05.

## Contexto

Cada mesa necesita orden estricto de jugadas, un temporizador autoritativo de 15 s y latencia < 200 ms p95, con 1.000 mesas activas y recuperación en ≤ 30 s ante la caída de un nodo. Redis cambió de licencia en 2024.

Alternativas evaluadas:

1. Leer y escribir el estado en PostgreSQL en cada jugada: simple, pero con latencia y contención altas.
2. Estado distribuido sin dueño, con bloqueos por jugada: complejo y propenso a carreras.
3. Nodo dueño por mesa con lease en un almacén en memoria e instantáneas de respaldo.

## Decisión

Cada mesa tiene un nodo dueño que la mantiene en memoria, con un lease en Valkey 8 (BSD-3) renovado periódicamente. Tras cada jugada se guarda una instantánea en Valkey y los eventos se registran en `GameJournal` (PostgreSQL). Si el lease vence, otro nodo lo toma y reconstruye la mesa desde la instantánea más los eventos posteriores. Se usa Valkey en lugar de Redis por licencia; Redis 8 bajo AGPL queda como alternativa compatible.

## Consecuencias

- **Positivas:** latencia en memoria y orden estricto sin bloqueos distribuidos.
- **Negativas:** los comandos deben enrutarse al nodo dueño (afinidad o reenvío) y la mesa queda indisponible durante la conmutación.

## Cumplimiento (Compliance)

- Prueba de caos (ESC-05): matar un pod en carga; la mesa se reconstruye en ≤ 30 s con un hash de estado idéntico al previo.
- Prueba con Testcontainers: nunca existen dos dueños simultáneos para la misma mesa.
- k6: p95 < 200 ms con 1.000 mesas (ESC-03, ESC-04).

## Notas

- Autor: Alejandro Castro (Arq. de Dominio y Tecnologías)
- Revisión: Revisado y aprobado por Julián Diaz (Arq. de Aplicaciones y Datos)
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
