-- =====================================================================================
-- Reglas de integridad que una CHECK no puede expresar y vistas derivadas (sin redundancia).
-- =====================================================================================

-- 1) Doble partida: la suma de las líneas de cada transacción es 0. Se verifica al COMMIT
--    (constraint trigger diferido) para permitir insertar las líneas una a una.
CREATE FUNCTION billetera.fn_transaccion_balanceada() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    v_suma NUMERIC;
BEGIN
    SELECT COALESCE(SUM(monto), 0) INTO v_suma FROM billetera.linea_contable WHERE id_transaccion = NEW.id_transaccion;
    IF v_suma <> 0 THEN
        RAISE EXCEPTION 'Transacción % desbalanceada: suma = %', NEW.id_transaccion, v_suma USING ERRCODE = '23514';
    END IF;
    RETURN NULL;
END $$;

CREATE CONSTRAINT TRIGGER tg_transaccion_balanceada
    AFTER INSERT ON billetera.linea_contable
    DEFERRABLE INITIALLY DEFERRED
    FOR EACH ROW EXECUTE FUNCTION billetera.fn_transaccion_balanceada();

-- 2) Libro inmutable: ni UPDATE ni DELETE sobre el libro contable ni sobre el diario de eventos.
CREATE FUNCTION billetera.fn_solo_insercion() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'La tabla %.% es de solo inserción', TG_TABLE_SCHEMA, TG_TABLE_NAME USING ERRCODE = '42501';
END $$;

CREATE TRIGGER tg_linea_inmutable BEFORE UPDATE OR DELETE ON billetera.linea_contable
    FOR EACH ROW EXECUTE FUNCTION billetera.fn_solo_insercion();
CREATE TRIGGER tg_transaccion_inmutable BEFORE UPDATE OR DELETE ON billetera.transaccion_contable
    FOR EACH ROW EXECUTE FUNCTION billetera.fn_solo_insercion();
CREATE TRIGGER tg_evento_inmutable BEFORE UPDATE OR DELETE ON auditoria.evento_partida
    FOR EACH ROW EXECUTE FUNCTION billetera.fn_solo_insercion();

-- 3) Recompras: máximo según la modalidad (2) y solo en modalidades que la permiten.
CREATE FUNCTION puntuacion.fn_limite_recompras() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    v_max SMALLINT;
BEGIN
    SELECT m.max_recompras INTO v_max
      FROM mesa.partida p JOIN mesa.tipo_mesa t ON t.id_tipo_mesa = p.id_tipo_mesa
      JOIN mesa.modalidad m ON m.codigo = t.codigo_modalidad
     WHERE p.id_partida = NEW.id_partida;
    IF NEW.numero_vida - 1 > v_max THEN
        RAISE EXCEPTION 'El asiento % supera el máximo de % recompras', NEW.posicion, v_max USING ERRCODE = '23514';
    END IF;
    RETURN NEW;
END $$;

CREATE TRIGGER tg_limite_recompras BEFORE INSERT ON puntuacion.vida
    FOR EACH ROW EXECUTE FUNCTION puntuacion.fn_limite_recompras();

-- 4) Acumulado de cada vida = puntaje heredado + puntos de sus rondas (no se almacena: 3FN).
CREATE VIEW puntuacion.v_acumulado_vida AS
SELECT v.id_partida, v.posicion, v.numero_vida, v.ronda_inicio, v.ronda_eliminacion,
       v.puntaje_inicial + COALESCE(SUM(r.puntos), 0) AS acumulado
  FROM puntuacion.vida v
  LEFT JOIN puntuacion.resultado_ronda r
         ON r.id_partida = v.id_partida AND r.posicion = v.posicion AND r.numero_vida = v.numero_vida
 GROUP BY v.id_partida, v.posicion, v.numero_vida, v.ronda_inicio, v.ronda_eliminacion, v.puntaje_inicial;

-- 5) Clasificación vigente frente al límite 51/101 (vidas abiertas).
CREATE VIEW puntuacion.v_clasificacion AS
SELECT a.id_partida, a.posicion, a.numero_vida, a.acumulado, t.limite_puntos,
       (a.acumulado >= t.limite_puntos) AS alcanza_limite,
       a.numero_vida - 1 AS recompras_usadas
  FROM puntuacion.v_acumulado_vida a
  JOIN mesa.partida p   ON p.id_partida = a.id_partida
  JOIN mesa.tipo_mesa t ON t.id_tipo_mesa = p.id_tipo_mesa
 WHERE a.ronda_eliminacion IS NULL;

-- 6) Saldos derivados del libro (no hay columna "saldo" que pueda divergir).
CREATE VIEW billetera.v_saldo_cuenta AS
SELECT c.id_cuenta, c.tipo, c.id_jugador, c.id_partida, COALESCE(SUM(l.monto), 0) AS saldo
  FROM billetera.cuenta c
  LEFT JOIN billetera.linea_contable l ON l.id_cuenta = c.id_cuenta
 GROUP BY c.id_cuenta, c.tipo, c.id_jugador, c.id_partida;
