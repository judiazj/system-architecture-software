-- =====================================================================================
-- Migración V4: ADR-09 (Outbox con reintentos acotados y DLQ),
--               ADR-10 (Acumulado materializado en puntuacion.vida),
--               ADR-11 (Integridad SHA-256 y versión de plug-in).
-- =====================================================================================

-- ------------------------------------------------------------------ ADR-09: Outbox DLQ
CREATE TABLE auditoria.intento_publicacion (
    id_publicacion   UUID         PRIMARY KEY,
    listener_id      VARCHAR(512) NOT NULL,
    intentos         SMALLINT     NOT NULL DEFAULT 1 CHECK (intentos BETWEEN 1 AND 5),
    ultimo_sqlstate  VARCHAR(10)  NULL,
    ultimo_error     TEXT         NULL,
    actualizado_en   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE auditoria.evento_fallido (
    id_evento_fallido  BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_publicacion     UUID         NOT NULL UNIQUE,
    listener_id        VARCHAR(512) NOT NULL,
    tipo_evento        VARCHAR(512) NOT NULL,
    carga_serializada  TEXT         NOT NULL,
    intentos           SMALLINT     NOT NULL CHECK (intentos >= 1),
    sqlstate           VARCHAR(10)  NULL,
    ultimo_error       TEXT         NOT NULL,
    estado             VARCHAR(15)  NOT NULL DEFAULT 'PENDIENTE'
                       CHECK (estado IN ('PENDIENTE', 'REPROCESADO', 'DESCARTADO')),
    registrado_en      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    resuelto_en        TIMESTAMPTZ  NULL
);

CREATE INDEX ix_evento_fallido_pendientes
    ON auditoria.evento_fallido (registrado_en)
    WHERE estado = 'PENDIENTE';

-- ------------------------------------------------------------------ ADR-10: Acumulado materializado
ALTER TABLE puntuacion.vida
    ADD COLUMN acumulado SMALLINT NOT NULL DEFAULT 0;

UPDATE puntuacion.vida v
   SET acumulado = a.acumulado
  FROM puntuacion.v_acumulado_vida a
 WHERE a.id_partida = v.id_partida
   AND a.posicion = v.posicion
   AND a.numero_vida = v.numero_vida;

CREATE OR REPLACE FUNCTION puntuacion.fn_inicializar_acumulado_vida() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    NEW.acumulado := NEW.puntaje_inicial;
    RETURN NEW;
END $$;

CREATE TRIGGER tg_vida_inicializar_acumulado
    BEFORE INSERT ON puntuacion.vida
    FOR EACH ROW EXECUTE FUNCTION puntuacion.fn_inicializar_acumulado_vida();

CREATE OR REPLACE FUNCTION puntuacion.fn_actualizar_acumulado_vida() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    UPDATE puntuacion.vida
       SET acumulado = acumulado + NEW.puntos
     WHERE id_partida = NEW.id_partida
       AND posicion = NEW.posicion
       AND numero_vida = NEW.numero_vida;
    RETURN NEW;
END $$;

CREATE TRIGGER tg_resultado_ronda_actualizar_acumulado
    AFTER INSERT ON puntuacion.resultado_ronda
    FOR EACH ROW EXECUTE FUNCTION puntuacion.fn_actualizar_acumulado_vida();

-- Inmutabilidad de resultado_ronda para preservar el invariante con vida.acumulado (ADR-10)
CREATE TRIGGER tg_resultado_ronda_inmutable
    BEFORE UPDATE OR DELETE ON puntuacion.resultado_ronda
    FOR EACH ROW EXECUTE FUNCTION billetera.fn_solo_insercion();

-- v_clasificacion lee la columna materializada sin agregación (ADR-10); v_acumulado_vida queda para conciliación.
CREATE OR REPLACE VIEW puntuacion.v_clasificacion AS
SELECT v.id_partida,
       v.posicion,
       v.numero_vida,
       v.acumulado::BIGINT AS acumulado,
       t.limite_puntos,
       (v.acumulado >= t.limite_puntos) AS alcanza_limite,
       v.numero_vida - 1 AS recompras_usadas
  FROM puntuacion.vida v
  JOIN mesa.partida p   ON p.id_partida = v.id_partida
  JOIN mesa.tipo_mesa t ON t.id_tipo_mesa = p.id_tipo_mesa
 WHERE v.ronda_eliminacion IS NULL;

-- ------------------------------------------------------------------ ADR-11: Despliegue desacoplado de plug-ins
ALTER TABLE mesa.modalidad
    ADD COLUMN sha256_plugin CHAR(64) NULL;

ALTER TABLE mesa.partida
    ADD COLUMN version_plugin VARCHAR(32) NOT NULL DEFAULT '0.1.0-SNAPSHOT';
