-- ============================================================
-- Captura calificaciones de ejemplo: P1, P2 y P3 en 8, 9 o 10
-- (al azar) para TODOS los alumnos y materias ya registrados.
-- Correlo despues de que existan filas en "calificacion"
-- (se generan solas al entrar a Calificaciones como profesor).
-- ============================================================

USE cal_db;

UPDATE calificacion
SET
    p1 = FLOOR(8 + RAND() * 3),  -- numero entero entre 8 y 10
    p2 = FLOOR(8 + RAND() * 3),
    p3 = FLOOR(8 + RAND() * 3);

-- Para revisar el resultado:
-- SELECT * FROM calificacion;
