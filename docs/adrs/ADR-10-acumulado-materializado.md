# ADR-10: Acumulado de puntaje materializado en la transacción de liquidación

## Estado

Accepted (Entregable 3). Modifica ADR-04 sobre el acumulado (los saldos contables siguen siendo vistas). Implementado en `V4__outbox_dlq_y_acumulado_materializado.sql` (columna `puntuacion.vida.acumulado`, triggers de inicialización/incremento e inmutabilidad de `resultado_ronda`, vista `v_clasificacion`), `VidaEntity`, `Vida` y verificado en el job `db-migraciones-postgresql` del pipeline CI.

## Contexto

En el Apuntado a 51/101 el acumulado de una vida es `puntaje_inicial + Σ resultado_ronda.puntos`. ADR-04 lo calcula al vuelo con la vista `puntuacion.v_acumulado_vida` (SUM con GROUP BY) para respetar la 3FN. La vista se lee al evaluar eliminaciones en cada cierre, al calcular el peor puntaje vivo para una recompra, al reconectar un jugador y en cada consulta de clasificación. Con 6.000 conexiones (y más en el escenario de la sección 5.3) esas lecturas recaen sobre el primario de PostgreSQL y recalculan un valor que solo cambia una vez por ronda.

Alternativas:
1. Mantener la vista (3FN pura).
2. Vista materializada con `REFRESH MATERIALIZED VIEW`: el refresco recalcula todo y deja datos obsoletos entre refrescos.
3. Columna `acumulado` en `puntuacion.vida`, actualizada en la misma transacción T2 que inserta `resultado_ronda`.
4. Solo caché en Valkey, sin columna: el valor no sería durable ni verificable en SQL.

## Decisión

Se adopta la alternativa 3, con la copia caliente que ya existe en el nodo dueño.

1. `puntuacion.vida` gana la columna `acumulado SMALLINT NOT NULL`, inicializada con `puntaje_inicial` al abrir la vida (también en recompras, RD-35).
2. Un trigger `AFTER INSERT ON puntuacion.resultado_ronda` suma `NEW.puntos` a la vida correspondiente dentro de la misma transacción. `resultado_ronda` pasa a ser de solo inserción (mismo trigger `fn_solo_insercion` del libro), de modo que el invariante no se pueda romper con UPDATE o DELETE.
3. `v_clasificacion` lee la columna. `v_acumulado_vida` se conserva solo como vista de conciliación.
4. Las lecturas del juego (vista de cada jugador, reconexión) no consultan PostgreSQL: leen el acumulado del `EstadoMesa` del nodo dueño y de su instantánea en Valkey (ADR-06), que se actualiza tras el COMMIT de T2.

## Consecuencias

- Positivas: leer el acumulado cuesta una lectura por clave primaria en lugar de una agregación; la escritura adicional (a lo sumo 6 filas por ronda) ocurre bajo el bloqueo `FOR UPDATE` de la partida que T2 ya toma, sin contención nueva; el valor es durable y verificable.
- Negativas: se rompe deliberadamente la 3FN (atributo derivado almacenado); el invariante depende de un trigger y de que `resultado_ronda` sea inmutable; hay que mantener la conciliación en las pruebas.

## Cumplimiento (Compliance)

- Job `db-migraciones-postgresql` en CI (PostgreSQL 16.4): aplica `V4` y verifica la columna materializada `puntuacion.vida.acumulado`, sus triggers y la vista `v_clasificacion`.
- Conciliación SQL de invariante: `SELECT … FROM puntuacion.vida v JOIN puntuacion.v_acumulado_vida a USING (id_partida, posicion, numero_vida) WHERE v.acumulado <> a.acumulado` devuelve 0 filas.
- Verificación: un UPDATE o DELETE sobre `resultado_ronda` es rechazado (SQLSTATE 42501).
- Revisión de plan: `EXPLAIN` de la consulta de clasificación no contiene `HashAggregate` ni `GroupAggregate`.
- Consulta nocturna de conciliación en producción con el mismo criterio de 0 filas.

## Notas

Diagrama de secuencia en `modelos/uml/secuencia-cierre-liquidacion.puml` (paso 4 de T2). Modifica ADR-04 respecto al acumulado de puntaje.

- Autor: Julián Diaz (Arq. de Aplicaciones y Datos)
- Revisión: Revisado y aprobado por Alejandro Castro (Arq. de Dominio y Tecnologías)
- Fecha: noviembre de 2026
- Formato: Michael Nygard, ampliado por Richards & Ford (2025, cap. 21)
