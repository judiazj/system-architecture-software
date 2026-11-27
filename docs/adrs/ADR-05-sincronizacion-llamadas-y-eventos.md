# ADR-05: Llamadas síncronas en proceso para comandos y eventos locales con outbox para reacciones

## Estado

Accepted. Consolida el outbox transaccional sin broker y es complementado por ADR-09 (Accepted) con consumidores idempotentes, reintentos acotados y DLQ.

## Contexto

El turno exige respuesta en < 200 ms p95; la liquidación exige consistencia total; los módulos no deben formar ciclos (TurnTimer ↔ TurnOrchestrator, Billetera ↔ Mesa).

Alternativas: (1) todo síncrono entre módulos; (2) todo por eventos asíncronos, incluida la validación de jugadas; (3) broker externo (RabbitMQ o Kafka) desde el MVP; (4) híbrido: síncrono en proceso cuando el llamador necesita la respuesta y eventos locales con outbox transaccional para lo demás.

## Decisión

Se adopta la alternativa 4 con una regla simple: si el llamador necesita la respuesta para continuar, se usa una interfaz síncrona en proceso (validarCierre, congelarGarantia, resolver); si es una reacción a algo que ya ocurrió, se publica un evento de dominio (RondaCerrada, TurnoExpirado, JugadorDesconectado, PuntajeRondaCalculado, SolvenciaInsuficiente, CondicionAdjudicada).

Los eventos se guardan en la misma transacción que el cambio de estado (registro de publicación de Spring Modulith en auditoria.event_publication) y se entregan al menos una vez; los consumidores son idempotentes. Valkey Pub/Sub solo difunde vistas entre nodos. RabbitMQ queda como evolución si un módulo se extrae.

## Consecuencias

- Positivas: latencia en proceso en el camino crítico; ausencia de ciclos; ningún evento se pierde si el nodo cae tras el COMMIT; sin infraestructura adicional.
- Negativas: consistencia eventual de milisegundos entre el cierre (T1) y la liquidación (T2); los consumidores deben ser idempotentes; los flujos asíncronos se depuran con trazas OpenTelemetry.

## Cumplimiento (Compliance)

- Gov02IndependenciaYCiclosTest.modulosSinCiclos: las dependencias de retorno solo existen como eventos.
- `BilleteraYLiquidacionTest` (liquidación RD-38, suma cero e idempotencia ante reintento de `RondaCerrada`) y verificación de esquema en PostgreSQL 16.4 en CI.
- Alerta de observabilidad: publicaciones incompletas en auditoria.event_publication durante más de 1 minuto.
- k6: p95 < 200 ms del comando de cierre con 6.000 conexiones (ESC-03).

## Notas

Diagrama de secuencia en la sección 2.4.

- Autores: Alejandro Castro (Arq. de Dominio y Tecnologías) y Julián Diaz (Arq. de Aplicaciones y Datos)
- Revisión: Aprobado por consenso del equipo
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
