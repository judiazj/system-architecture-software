# ADR-09: Consumidores idempotentes, reintentos acotados y cola de mensajes muertos (DLQ) para el outbox

## Estado

Accepted (Entregable 3). Complementa ADR-05. Implementado en la migración `V4__outbox_dlq_y_acumulado_materializado.sql` (`auditoria.intento_publicacion`, `auditoria.evento_fallido`), `ClasificadorErroresSql`, `IntentoPublicacionEntity`, `EventoFallidoEntity` y verificado por `ClasificadorErroresSqlTest` y el job `db-migraciones-postgresql` del pipeline CI.

## Contexto

ADR-05 entrega los eventos locales al menos una vez mediante el registro de publicación de Spring Modulith (`auditoria.event_publication`): una publicación queda incompleta hasta que su listener termina sin error y se vuelve a enviar mientras siga incompleta. ADR-04 protege la liquidación con la clave `liquidacion:<partida>:<ronda>` (UNIQUE en `billetera.transaccion_contable`).

La revisión señaló el punto de falla: si la transacción T2 hizo COMMIT pero la publicación no alcanzó a marcarse completada (caída del nodo o fallo de red entre ambos pasos), el reenvío choca contra la restricción UNIQUE. Si el listener trata esa violación como un error, el evento se reintenta para siempre y cada intento escribe una traza de error. Lo mismo ocurre con cualquier evento que falla de forma determinista (carga mal serializada, violación de un CHECK, defecto de código): es un evento envenenado. El resultado es consumo de CPU, conexiones y disco sin avance.

Fuerzas: cero liquidaciones dobles (R03), cero eventos perdidos (RPO = 0), logs acotados, operación sencilla sin broker externo (ADR-05).

Alternativas:
1. Mantener el reenvío ilimitado y depender de la alerta de publicaciones incompletas.
2. Consumidor idempotente que trata el duplicado como éxito, sin límite de reintentos para el resto.
3. Consumidor idempotente + clasificación de errores + reintentos acotados con espera exponencial + DLQ en PostgreSQL.
4. Introducir RabbitMQ en el MVP para usar su DLQ nativa.

## Decisión

Se adopta la alternativa 3.

1. **Duplicado = éxito.** Antes de escribir, el listener consulta `RepositorioLedger.existe(clave)`. Si la clave existe, o si el INSERT falla con SQLSTATE 23505 sobre `transaccion_contable.clave_idempotencia`, el listener termina sin error y la publicación se marca completada. Nunca se reintenta un duplicado.
2. **Clasificación de errores.** Transitorios: pérdida de conexión, `40001` (serialización), `40P01` (deadlock), `55P03` (lock no disponible) y tiempo de espera. No transitorios: cualquier otra violación de integridad (`23xxx` distinta de la clave de idempotencia), errores de datos (`22xxx`) y errores de deserialización.
3. **Reintentos acotados.** Los errores transitorios se reintentan hasta 5 veces con espera exponencial (1 s, 2 s, 4 s, 8 s, 16 s). El contador de intentos se guarda por publicación en una tabla propia (`auditoria.intento_publicacion`), escrita en una transacción independiente de la que falló.
4. **DLQ.** Un error no transitorio o el quinto intento fallido inserta una fila en `auditoria.evento_fallido` (id de publicación, listener, tipo de evento, carga serializada, intentos, SQLSTATE, último error, fechas y estado PENDIENTE / REPROCESADO / DESCARTADO) y marca la publicación como completada para que el registro deje de reenviarla.
5. **Logs y alerta.** Una línea WARN por reintento con limitación de frecuencia y una sola línea ERROR al entrar en la DLQ. Métrica `cartas_dlq_eventos_total` y alerta en Grafana cuando la DLQ tiene filas PENDIENTE.
6. **Reproceso.** Una operación de administración vuelve a publicar un evento de la DLQ una vez corregida la causa. La idempotencia de la alternativa 1 hace seguro el reproceso.

## Consecuencias

- Positivas: el reenvío nunca choca indefinidamente contra la restricción UNIQUE; los eventos envenenados salen del ciclo en a lo sumo 5 intentos; los logs quedan acotados; ningún evento se pierde (queda en la DLQ con su carga); no se agrega infraestructura.
- Negativas: dos tablas nuevas (migración V4) y una política de clasificación que mantener; un evento en la DLQ deja la ronda en estado CERRADA (sin LIQUIDADA) hasta el reproceso, lo que exige intervención operativa; la clasificación por SQLSTATE acopla el listener a PostgreSQL (aceptable: ADR-04 fija el motor).

## Cumplimiento (Compliance)

- `BilleteraYLiquidacionTest`: procesar dos veces el cierre de la misma ronda deja exactamente una transacción contable idempotente.
- `ClasificadorErroresSqlTest`: verifica que cada SQLSTATE listado (`23505`, `40001`, `40P01`, `55P03`, `22xxx`, `23xxx`) se clasifica en la categoría esperada (duplicado, transitorio o permanente).
- Job `db-migraciones-postgresql` en CI (PostgreSQL 16.4): verifica la existencia e integridad de `auditoria.intento_publicacion` y `auditoria.evento_fallido` (`V4`).
- Fitness function operativa (producción): `SELECT count(*) FROM auditoria.event_publication WHERE completion_date IS NULL AND publication_date < now() - interval '5 minutes'` debe ser 0.

## Notas

Diagrama de secuencia en `modelos/uml/secuencia-cierre-liquidacion.puml` (fragmento `opt` de la DLQ). Riesgos relacionados: R03 y R12. Complementa ADR-05.

- Autores: Alejandro Castro (Arq. de Dominio y Tecnologías) y Julián Diaz (Arq. de Aplicaciones y Datos)
- Revisión: Aprobado por consenso del equipo
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
