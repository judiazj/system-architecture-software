-- =====================================================================================
-- Datos de catálogo: pintas, valores, las 108 cartas, tipos de cierre, condiciones,
-- modalidades (registro de plug-ins) y tipos de mesa de ejemplo (RD-37).
-- =====================================================================================
INSERT INTO juego.pinta (codigo, jerarquia, color) VALUES
    ('DIAMANTE', 4, 'ROJO'), ('CORAZON', 3, 'ROJO'), ('PICA', 2, 'NEGRO'), ('TREBOL', 1, 'NEGRO');

INSERT INTO juego.valor (codigo, orden, puntos) VALUES
    ('DOS', 0, 2), ('TRES', 1, 3), ('CUATRO', 2, 4), ('CINCO', 3, 5), ('SEIS', 4, 6), ('SIETE', 5, 7),
    ('OCHO', 6, 8), ('NUEVE', 7, 9), ('DIEZ', 8, 10), ('J', 9, 10), ('Q', 10, 10), ('K', 11, 10), ('AS', 12, 10);

INSERT INTO juego.carta (codigo, codigo_valor, codigo_pinta, copia, es_joker)
SELECT v.codigo || '-' || p.codigo || '-' || c.copia, v.codigo, p.codigo, c.copia, FALSE
  FROM juego.valor v CROSS JOIN juego.pinta p CROSS JOIN (VALUES (1), (2)) AS c(copia);
INSERT INTO juego.carta (codigo, codigo_valor, codigo_pinta, copia, es_joker)
SELECT 'JOKER-' || n, NULL, NULL, n, TRUE FROM generate_series(1, 4) AS n;

INSERT INTO juego.tipo_cierre (codigo, tokens, ajuste_puntos) VALUES
    ('TOQUE', 0, 0), ('PERFECTO', 2, -10), ('EMPINTADO', 3, -25);

INSERT INTO juego.condicion (codigo, nombre, fase, tokens, admite_comodin, nivel_jerarquia) VALUES
    ('MAYOR', 'Mayor', 'INICIAL', 1, FALSE, NULL),
    ('MENOR', 'Menor', 'INICIAL', 1, FALSE, NULL),
    ('PAR_MAYOR', 'Par Mayor', 'INICIAL', 1, FALSE, NULL),
    ('PAR_MENOR', 'Par Menor', 'INICIAL', 1, FALSE, NULL),
    ('AS_DIAMANTE_UNO', 'As de Diamantes (uno)', 'INICIAL', 1, FALSE, NULL),
    ('AS_DIAMANTE_DOS', 'As de Diamantes (dos)', 'INICIAL', 2, FALSE, NULL),
    ('RETRATO', 'Retrato', 'DESARROLLO', 1, FALSE, NULL),
    ('TERNA_RUSA', 'Terna Rusa', 'DESARROLLO', 1, FALSE, NULL),
    ('CUARTA_CRUZADA', 'Cuarta Cruzada', 'DESARROLLO', 1, FALSE, 5),
    ('CUARTA_RUSA_ROJA', 'Cuarta Rusa Roja', 'DESARROLLO', 1, FALSE, 4),
    ('CUARTA_RUSA_NEGRA', 'Cuarta Rusa Negra', 'DESARROLLO', 1, FALSE, 3),
    ('CUARTA_ESCALERA', 'Cuarta de Escalera', 'DESARROLLO', 1, FALSE, 2),
    ('CUARTA_NORMAL', 'Cuarta Normal', 'DESARROLLO', 1, FALSE, 1),
    ('QUINTA', 'Quinta', 'DESARROLLO', 1, FALSE, NULL),
    ('SEXTA', 'Sexta', 'DESARROLLO', 1, FALSE, NULL),
    ('SEPTIMA', 'Séptima', 'DESARROLLO', 1, FALSE, NULL),
    ('OCTAVA', 'Octava', 'DESARROLLO', 1, FALSE, NULL),
    ('NOVENA', 'Novena', 'DESARROLLO', 1, TRUE, NULL),
    ('DECIMA', 'Décima', 'DESARROLLO', 1, TRUE, NULL),
    ('CIERRE_PERFECTO', 'Cierre Perfecto', 'CIERRE', 2, FALSE, NULL),
    ('CIERRE_EMPINTADO', 'Cierre Empintado', 'CIERRE', 3, FALSE, NULL);

INSERT INTO mesa.modalidad (codigo, nombre, id_plugin, version_contrato, rondas_colchon, max_recompras, max_recargas) VALUES
    ('NORMAL',   'Juego Normal (Cierre Clásico)', 'co.edu.unal.cartas.reglas.plugins.clasica.ProveedorReglaClasica', 1, 1, 0, 0),
    ('APUNTADO', 'Juego Apuntado (51/101)',       'co.edu.unal.cartas.reglas.plugins.apuntado.ProveedorReglaApuntado', 1, 3, 2, 2);

INSERT INTO mesa.tipo_mesa (codigo, codigo_modalidad, nombre, entrada_usd, valor_token_usd, limite_puntos) VALUES
    ('NORMAL-BASICA',  'NORMAL',   'Normal básica',          2.00, 0.50, NULL),
    ('NORMAL-ALTA',    'NORMAL',   'Normal alta',           10.00, 1.00, NULL),
    ('APUNTADO-51',    'APUNTADO', 'Apuntado a 51',          5.00, 0.50, 51),
    ('APUNTADO-101',   'APUNTADO', 'Apuntado a 101',        10.00, 1.00, 101);
