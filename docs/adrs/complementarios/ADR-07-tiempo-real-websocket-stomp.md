# ADR-07: Comunicar el juego en tiempo real con WebSocket y STOMP

## Estado

Accepted. Renumerado desde ADR-05 al consolidar la serie principal ADR-01 a ADR-05.

## Contexto

El servidor debe empujar cambios de turno, reclamos y vencimientos a 6.000 conexiones simultáneas, y cada jugador solo puede ver su propia mano; en los desempates, solo los empatados ven las cartas (RD-31).

Alternativas evaluadas:

1. Sondeo HTTP periódico: latencia y carga innecesarias.
2. Server-Sent Events más REST: unidireccional y con dos canales.
3. WebSocket sin protocolo: bidireccional, pero obliga a inventar enrutamiento y suscripciones.
4. WebSocket con STOMP.

## Decisión

Spring WebSocket con STOMP: un destino por mesa para eventos públicos y colas por usuario para las vistas privadas. `TableEventBroadcaster` proyecta la vista de cada jugador. La difusión entre nodos usa Valkey Pub/Sub.

## Consecuencias

- **Positivas:** canal bidireccional estándar, con cliente maduro en Next.js y suscripciones por destino.
- **Negativas:** las conexiones con estado exigen balanceo con afinidad y límites de conexiones por pod.

## Cumplimiento (Compliance)

- Pruebas de contrato de vistas (ESC-06): ninguna vista contiene cartas ajenas.
- k6 con 6.000 conexiones WebSocket: p95 < 200 ms.
- ArchUnit: solo `TableEventBroadcaster` publica a destinos STOMP.

## Notas

- Autor: Alejandro Castro (Arq. de Dominio y Tecnologías)
- Revisión: Revisado y aprobado por Julián Diaz (Arq. de Aplicaciones y Datos)
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
