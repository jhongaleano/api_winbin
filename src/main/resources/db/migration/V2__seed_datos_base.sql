-- Datos mínimos para poder registrar usuarios y operar el ranking.
-- INSERT IGNORE: seguro si la BD ya tenía datos creados con ddl-auto=update.

INSERT IGNORE INTO cursos (id_curso, nombre_curso, puntos_totales) VALUES
    (1, 'Curso 1', 0),
    (2, 'Curso 2', 0),
    (3, 'Curso 3', 0);

INSERT IGNORE INTO materiales (id_material, nombre_material) VALUES
    (1, 'Plastico'),
    (2, 'Papel'),
    (3, 'Organico'),
    (4, 'Vidrio'),
    (5, 'Metal');

INSERT IGNORE INTO categoriaPuntaje (id_categoria, tamanno, puntos, id_material) VALUES
    (1, 'pequeño', 5, 1),
    (2, 'mediano', 10, 1),
    (3, 'grande', 15, 1),
    (4, 'pequeño', 5, 2),
    (5, 'mediano', 10, 2),
    (6, 'grande', 15, 2),
    (7, 'pequeño', 5, 3),
    (8, 'mediano', 10, 3),
    (9, 'grande', 15, 3),
    (10, 'pequeño', 5, 4),
    (11, 'mediano', 10, 4),
    (12, 'grande', 15, 4),
    (13, 'pequeño', 5, 5),
    (14, 'mediano', 10, 5),
    (15, 'grande', 15, 5);

INSERT IGNORE INTO periodoRanking (id_periodo, nombre_periodo, fecha_inicio, fecha_fin, activo) VALUES
    ('PER-2026-03-100001', 'Periodo Marzo 2026', '2026-03-01', '2026-03-31', 1);
