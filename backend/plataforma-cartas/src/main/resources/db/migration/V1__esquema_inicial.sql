-- =====================================================================================
-- Plataforma de Cartas y Micro-Apuestas · Esquema relacional en 3FN (PostgreSQL 16)
-- Un esquema por módulo (ADR-01, ADR-04). Las llaves foráneas entre esquemas solo apuntan
-- hacia el dueño estable de la entidad (mesa.partida, mesa.asiento, mesa.jugador).
-- =====================================================================================
CREATE SCHEMA mesa;
CREATE SCHEMA juego;
CREATE SCHEMA puntuacion;
CREATE SCHEMA billetera;
CREATE SCHEMA auditoria;

-- ------------------------------------------------------------------ módulo Mesa
CREATE TABLE mesa.jugador (
    id_jugador   UUID         PRIMARY KEY,
    alias        VARCHAR(30)  NOT NULL UNIQUE,
    sujeto_idp   VARCHAR(64)  NOT NULL UNIQUE,          -- "sub" del token OIDC de Keycloak
    creado_en    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Registro persistente de plug-ins del microkernel: un tipo de mesa solo puede usar
-- una modalidad cuyo plug-in esté registrado con la versión vigente del contrato.
CREATE TABLE mesa.modalidad (
    codigo            VARCHAR(20)  PRIMARY KEY,         -- NORMAL, APUNTADO
    nombre            VARCHAR(60)  NOT NULL,
    id_plugin         VARCHAR(80)  NOT NULL UNIQUE,
    version_contrato  SMALLINT     NOT NULL CHECK (version_contrato > 0),
    rondas_colchon    SMALLINT     NOT NULL CHECK (rondas_colchon BETWEEN 1 AND 3),   -- RD-40
    max_recompras     SMALLINT     NOT NULL CHECK (max_recompras BETWEEN 0 AND 2),    -- RD-35
    max_recargas      SMALLINT     NOT NULL CHECK (max_recargas BETWEEN 0 AND 2)      -- RD-42
);

CREATE TABLE mesa.tipo_mesa (                            -- RD-37
    id_tipo_mesa      INTEGER      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo            VARCHAR(30)  NOT NULL UNIQUE,
    codigo_modalidad  VARCHAR(20)  NOT NULL REFERENCES mesa.modalidad (codigo),
    nombre            VARCHAR(60)  NOT NULL,
    entrada_usd       NUMERIC(12,2) NOT NULL CHECK (entrada_usd > 0),
    valor_token_usd   NUMERIC(12,2) NOT NULL CHECK (valor_token_usd > 0),
    limite_puntos     SMALLINT     NULL CHECK (limite_puntos IN (51, 101)),
    umbral_sobrante   SMALLINT     NOT NULL DEFAULT 5 CHECK (umbral_sobrante BETWEEN 0 AND 5),
    activo            BOOLEAN      NOT NULL DEFAULT TRUE,
    -- El límite existe si y solo si la modalidad es Apuntado
    CONSTRAINT ck_tipo_mesa_limite CHECK ((codigo_modalidad = 'APUNTADO') = (limite_puntos IS NOT NULL))
);

CREATE TABLE mesa.partida (
    id_partida        UUID         PRIMARY KEY,
    id_tipo_mesa      INTEGER      NOT NULL REFERENCES mesa.tipo_mesa (id_tipo_mesa),
    id_administrador  UUID         NOT NULL REFERENCES mesa.jugador (id_jugador),
    estado            VARCHAR(12)  NOT NULL CHECK (estado IN ('ABIERTA', 'EN_CURSO', 'FINALIZADA', 'CANCELADA')),
    creada_en         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    finalizada_en     TIMESTAMPTZ  NULL,
    compromiso_hash   CHAR(64)     NOT NULL,             -- SHA-256 del orden del mazo (RD-08)
    sal_revelada      VARCHAR(64)  NULL,
    version           INTEGER      NOT NULL DEFAULT 0,   -- bloqueo optimista
    CONSTRAINT ck_partida_fin CHECK ((estado = 'FINALIZADA') = (finalizada_en IS NOT NULL))
);

CREATE TABLE mesa.asiento (                              -- relación identificante con partida
    id_partida   UUID        NOT NULL REFERENCES mesa.partida (id_partida),
    posicion     SMALLINT    NOT NULL CHECK (posicion BETWEEN 1 AND 6),               -- RD-05
    id_jugador   UUID        NOT NULL REFERENCES mesa.jugador (id_jugador),
    estado       VARCHAR(12) NOT NULL CHECK (estado IN ('ACTIVO', 'ELIMINADO', 'EXPULSADO', 'DESCONECTADO', 'RETIRADO')),
    timeouts     SMALLINT    NOT NULL DEFAULT 0 CHECK (timeouts BETWEEN 0 AND 2),     -- RD-12, RD-13
    recargas     SMALLINT    NOT NULL DEFAULT 0 CHECK (recargas BETWEEN 0 AND 2),     -- RD-42
    PRIMARY KEY (id_partida, posicion),
    CONSTRAINT uq_asiento_jugador UNIQUE (id_partida, id_jugador)
);

-- ------------------------------------------------------------------ módulo Juego (catálogos)
CREATE TABLE juego.pinta (
    codigo     VARCHAR(10) PRIMARY KEY,
    jerarquia  SMALLINT    NOT NULL UNIQUE,              -- ♦4 > ♥3 > ♠2 > ♣1 (RD-03)
    color      VARCHAR(5)  NOT NULL CHECK (color IN ('ROJO', 'NEGRO'))
);

CREATE TABLE juego.valor (
    codigo  VARCHAR(6) PRIMARY KEY,
    orden   SMALLINT   NOT NULL UNIQUE CHECK (orden BETWEEN 0 AND 12),
    puntos  SMALLINT   NOT NULL CHECK (puntos BETWEEN 2 AND 10)                     -- RD-04
);

CREATE TABLE juego.carta (                               -- 108 cartas físicas (RD-02)
    codigo        VARCHAR(20) PRIMARY KEY,
    codigo_valor  VARCHAR(6)  NULL REFERENCES juego.valor (codigo),
    codigo_pinta  VARCHAR(10) NULL REFERENCES juego.pinta (codigo),
    copia         SMALLINT    NOT NULL CHECK (copia BETWEEN 1 AND 4),
    es_joker      BOOLEAN     NOT NULL,
    CONSTRAINT ck_carta_joker CHECK (
        (es_joker AND codigo_valor IS NULL AND codigo_pinta IS NULL) OR
        (NOT es_joker AND codigo_valor IS NOT NULL AND codigo_pinta IS NOT NULL AND copia <= 2)),
    CONSTRAINT uq_carta_fisica UNIQUE NULLS NOT DISTINCT (codigo_valor, codigo_pinta, copia)
);

CREATE TABLE juego.tipo_cierre (                         -- RD-21, RD-33
    codigo         VARCHAR(10) PRIMARY KEY CHECK (codigo IN ('TOQUE', 'PERFECTO', 'EMPINTADO')),
    tokens         SMALLINT    NOT NULL,
    ajuste_puntos  SMALLINT    NOT NULL
);

CREATE TABLE juego.condicion (                           -- RD-29
    codigo           VARCHAR(20) PRIMARY KEY,
    nombre           VARCHAR(40) NOT NULL,
    fase             VARCHAR(10) NOT NULL CHECK (fase IN ('INICIAL', 'DESARROLLO', 'CIERRE')),
    tokens           SMALLINT    NOT NULL CHECK (tokens BETWEEN 1 AND 3),
    admite_comodin   BOOLEAN     NOT NULL DEFAULT FALSE,  -- solo Novena y Décima (planning v2)
    nivel_jerarquia  SMALLINT    NULL                     -- jerarquía de cuartas (RD-30)
);

-- ------------------------------------------------------------------ módulo Juego (rondas)
CREATE TABLE juego.ronda (                               -- 1:N acumulativo con partida
    id_partida        UUID        NOT NULL REFERENCES mesa.partida (id_partida),
    numero            SMALLINT    NOT NULL CHECK (numero >= 1),
    posicion_inicial  SMALLINT    NOT NULL,
    estado            VARCHAR(10) NOT NULL CHECK (estado IN ('EN_JUEGO', 'CERRADA', 'LIQUIDADA')),
    codigo_retrato    VARCHAR(20) NOT NULL REFERENCES juego.carta (codigo),
    iniciada_en       TIMESTAMPTZ NOT NULL DEFAULT now(),
    cerrada_en        TIMESTAMPTZ NULL,
    PRIMARY KEY (id_partida, numero),
    FOREIGN KEY (id_partida, posicion_inicial) REFERENCES mesa.asiento (id_partida, posicion)
);

CREATE TABLE juego.cierre (                              -- 0..1 por ronda
    id_partida          UUID        NOT NULL,
    numero_ronda        SMALLINT    NOT NULL,
    posicion_ganador    SMALLINT    NOT NULL,
    codigo_tipo_cierre  VARCHAR(10) NOT NULL REFERENCES juego.tipo_cierre (codigo),
    puntos_sobrantes    SMALLINT    NOT NULL CHECK (puntos_sobrantes BETWEEN 0 AND 5),   -- RD-19
    declarado_en        TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (id_partida, numero_ronda),
    FOREIGN KEY (id_partida, numero_ronda) REFERENCES juego.ronda (id_partida, numero),
    FOREIGN KEY (id_partida, posicion_ganador) REFERENCES mesa.asiento (id_partida, posicion),
    CONSTRAINT ck_cierre_sobrante CHECK ((codigo_tipo_cierre = 'TOQUE') = (puntos_sobrantes > 0))
);

CREATE TABLE juego.reclamo (                             -- RD-25, RD-27
    id_reclamo        BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_partida        UUID        NOT NULL,
    numero_ronda      SMALLINT    NOT NULL,
    posicion          SMALLINT    NOT NULL,
    codigo_condicion  VARCHAR(20) NOT NULL REFERENCES juego.condicion (codigo),
    resultado         VARCHAR(10) NOT NULL CHECK (resultado IN ('VALIDO', 'RECHAZADO')),
    reclamado_en      TIMESTAMPTZ NOT NULL DEFAULT now(),
    FOREIGN KEY (id_partida, numero_ronda) REFERENCES juego.ronda (id_partida, numero),
    FOREIGN KEY (id_partida, posicion) REFERENCES mesa.asiento (id_partida, posicion)
);

CREATE TABLE juego.reclamo_carta (                       -- 1FN: una fila por carta mostrada
    id_reclamo    BIGINT      NOT NULL REFERENCES juego.reclamo (id_reclamo),
    codigo_carta  VARCHAR(20) NOT NULL REFERENCES juego.carta (codigo),
    PRIMARY KEY (id_reclamo, codigo_carta)
);

CREATE TABLE juego.condicion_adjudicada (                -- RD-24: una vez por condición y ronda
    id_partida        UUID        NOT NULL,
    numero_ronda      SMALLINT    NOT NULL,
    codigo_condicion  VARCHAR(20) NOT NULL REFERENCES juego.condicion (codigo),
    id_reclamo        BIGINT      NOT NULL UNIQUE REFERENCES juego.reclamo (id_reclamo),
    adjudicada_en     TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (id_partida, numero_ronda, codigo_condicion),
    FOREIGN KEY (id_partida, numero_ronda) REFERENCES juego.ronda (id_partida, numero)
);

-- ------------------------------------------------------------------ módulo Puntuación
-- Una "vida" por asiento: la recompra abre la vida siguiente con el peor puntaje vivo (RD-35).
CREATE TABLE puntuacion.vida (
    id_partida         UUID     NOT NULL,
    posicion           SMALLINT NOT NULL,
    numero_vida        SMALLINT NOT NULL CHECK (numero_vida BETWEEN 1 AND 3),          -- máx. 2 recompras
    puntaje_inicial    SMALLINT NOT NULL,
    ronda_inicio       SMALLINT NOT NULL CHECK (ronda_inicio >= 1),
    ronda_eliminacion  SMALLINT NULL,
    PRIMARY KEY (id_partida, posicion, numero_vida),
    FOREIGN KEY (id_partida, posicion) REFERENCES mesa.asiento (id_partida, posicion),
    CONSTRAINT ck_vida_rondas CHECK (ronda_eliminacion IS NULL OR ronda_eliminacion >= ronda_inicio),
    CONSTRAINT ck_vida_inicial CHECK (numero_vida > 1 OR puntaje_inicial = 0)
);
-- A lo sumo una vida abierta por asiento
CREATE UNIQUE INDEX uq_vida_abierta ON puntuacion.vida (id_partida, posicion) WHERE ronda_eliminacion IS NULL;

CREATE TABLE puntuacion.resultado_ronda (                -- puntos de cada jugador en cada ronda (RD-33)
    id_partida    UUID     NOT NULL,
    numero_ronda  SMALLINT NOT NULL,
    posicion      SMALLINT NOT NULL,
    numero_vida   SMALLINT NOT NULL,
    puntos        SMALLINT NOT NULL,                     -- puede ser negativo (−10, −25)
    PRIMARY KEY (id_partida, numero_ronda, posicion),
    FOREIGN KEY (id_partida, numero_ronda) REFERENCES juego.ronda (id_partida, numero),
    FOREIGN KEY (id_partida, posicion, numero_vida) REFERENCES puntuacion.vida (id_partida, posicion, numero_vida)
);

-- ------------------------------------------------------------------ módulo Billetera (doble partida)
CREATE TABLE billetera.cuenta (
    id_cuenta   BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tipo        VARCHAR(10) NOT NULL CHECK (tipo IN ('DISPONIBLE', 'GARANTIA', 'BOLSA', 'CASA')),
    id_jugador  UUID        NULL REFERENCES mesa.jugador (id_jugador),
    id_partida  UUID        NULL REFERENCES mesa.partida (id_partida),
    CONSTRAINT ck_cuenta_titular CHECK (
        (tipo = 'DISPONIBLE' AND id_jugador IS NOT NULL AND id_partida IS NULL) OR
        (tipo = 'GARANTIA'   AND id_jugador IS NOT NULL AND id_partida IS NOT NULL) OR
        (tipo = 'BOLSA'      AND id_jugador IS NULL     AND id_partida IS NOT NULL) OR
        (tipo = 'CASA'       AND id_jugador IS NULL     AND id_partida IS NULL)),
    CONSTRAINT uq_cuenta UNIQUE NULLS NOT DISTINCT (tipo, id_jugador, id_partida)
);

CREATE TABLE billetera.transaccion_contable (
    id_transaccion      BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tipo                VARCHAR(12)  NOT NULL CHECK (tipo IN ('INGRESO', 'LIQUIDACION', 'RECOMPRA', 'RECARGA',
                                                               'PAGO_BOLSA', 'LIBERACION')),
    clave_idempotencia  VARCHAR(120) NOT NULL UNIQUE,     -- p. ej. liquidacion:<partida>:<ronda>
    id_partida          UUID         NULL REFERENCES mesa.partida (id_partida),
    numero_ronda        SMALLINT     NULL,
    registrada_en       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    FOREIGN KEY (id_partida, numero_ronda) REFERENCES juego.ronda (id_partida, numero)
);

CREATE TABLE billetera.linea_contable (
    id_transaccion  BIGINT        NOT NULL REFERENCES billetera.transaccion_contable (id_transaccion),
    numero_linea    SMALLINT      NOT NULL,
    id_cuenta       BIGINT        NOT NULL REFERENCES billetera.cuenta (id_cuenta),
    monto           NUMERIC(14,2) NOT NULL CHECK (monto <> 0),     -- + débito / − crédito
    PRIMARY KEY (id_transaccion, numero_linea)
);
CREATE INDEX ix_linea_cuenta ON billetera.linea_contable (id_cuenta);

-- ------------------------------------------------------------------ módulo Transversal (auditoría)
CREATE TABLE auditoria.evento_partida (
    id_partida   UUID        NOT NULL REFERENCES mesa.partida (id_partida),
    secuencia    BIGINT      NOT NULL,
    tipo_evento  VARCHAR(40) NOT NULL,
    payload      JSONB       NOT NULL,                    -- carga opaca del evento; no se consulta por campos
    ocurrido_en  TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (id_partida, secuencia)
);

-- Registro de publicación de Spring Modulith (outbox transaccional, ADR-05)
CREATE TABLE auditoria.event_publication (
    id                UUID          PRIMARY KEY,
    listener_id       VARCHAR(512)  NOT NULL,
    event_type        VARCHAR(512)  NOT NULL,
    serialized_event  TEXT          NOT NULL,
    publication_date  TIMESTAMPTZ   NOT NULL,
    completion_date   TIMESTAMPTZ   NULL
);
CREATE INDEX ix_event_publication_pendientes ON auditoria.event_publication (publication_date) WHERE completion_date IS NULL;
