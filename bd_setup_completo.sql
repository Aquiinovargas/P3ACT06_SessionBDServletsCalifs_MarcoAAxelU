-- ============================================================
-- SETUP COMPLETO DE BASE DE DATOS - P3ACT6 (v2: roles + periodos)
-- Corre TODO este archivo de una sola vez, en orden, con un
-- usuario de MySQL que tenga permisos (ej. root):
--
--   mysql -u root -p < bd_setup_completo.sql
--
-- OJO: este script BORRA (DROP) las tablas antes de crearlas,
-- asi que si ya tenias datos capturados en la version anterior
-- (sin periodos) se van a perder. Es un setup limpio, pensado
-- para dejar corriendo la nueva version desde cero.
--
-- Que trae de nuevo esta version:
--   - Tabla "periodo": representa un cuatrimestre (ej. "9no A -
--     Mayo a Julio 2026"). Guarda grado, grupo, año y fechas.
--   - usuario.rol ahora es 'admin', 'maestro' o 'estudiante'
--     (antes solo existia 'admin' y 'alumno').
--   - alumno ya no guarda el grupo como texto libre: ahora
--     apunta a un periodo (idPeriodo), y de ahi se sabe su
--     grado, grupo y año actuales. Como el periodo NO se borra
--     al pasar al siguiente cuatrimestre, se puede consultar el
--     historial (ej. ver el 9no A del 2025 aunque el alumno ya
--     este en el 9no A del 2026).
--   - materia ahora tiene "grado" (9 o 10) y esta ligada a un
--     usuario con rol='maestro' (idUsuarioMaestro), en vez de
--     un campo de texto libre "profesor".
--   - calificacion ahora tambien guarda idPeriodo, para que una
--     calificacion siempre quede amarrada al cuatrimestre en el
--     que se capturo. Ademas, "Generar registros faltantes" ya
--     NO genera calificaciones de materias de 10mo para un
--     alumno que esta en un periodo de 9no (y viceversa).
-- ============================================================

-- 1) BASE DE DATOS
CREATE DATABASE IF NOT EXISTS cal_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 2) USUARIO DE LA APLICACION (el que usa ConexionMySQL.java)
CREATE USER IF NOT EXISTS 'appjsp'@'localhost' IDENTIFIED BY 'AppJsp2026*';
ALTER USER 'appjsp'@'localhost' IDENTIFIED BY 'AppJsp2026*';
GRANT ALL PRIVILEGES ON cal_db.* TO 'appjsp'@'localhost';
FLUSH PRIVILEGES;

USE cal_db;

DROP TABLE IF EXISTS calificacion;
DROP TABLE IF EXISTS alumno;
DROP TABLE IF EXISTS materia;
DROP TABLE IF EXISTS usuario;
DROP TABLE IF EXISTS periodo;

-- ============================================================
-- 3) TABLA PERIODO (cuatrimestres: grado + grupo + año)
-- ============================================================
CREATE TABLE periodo (
    idPeriodo   INT AUTO_INCREMENT PRIMARY KEY,
    grado       INT NOT NULL,               -- 9 o 10
    grupo       VARCHAR(1) NOT NULL,         -- 'A', 'B', etc.
    anio        INT NOT NULL,
    nombre      VARCHAR(80) NOT NULL,        -- ej. "9no A - Mayo a Julio 2026"
    fechaInicio DATE NOT NULL,
    fechaFin    DATE NOT NULL,
    activo      TINYINT(1) NOT NULL DEFAULT 0,
    UNIQUE KEY uq_periodo (grado, grupo, anio, fechaInicio)
);

-- El periodo actual (activo) del 9no A y 9no B, y uno historico
-- del mismo 9no A pero del año pasado, para poder comparar.
INSERT INTO periodo (grado, grupo, anio, nombre, fechaInicio, fechaFin, activo) VALUES
(9,  'A', 2026, '9no A - Mayo a Julio 2026', '2026-05-01', '2026-07-31', 1),
(9,  'A', 2025, '9no A - Mayo a Julio 2025', '2025-05-01', '2025-07-31', 0),
(9,  'B', 2026, '9no B - Mayo a Julio 2026', '2026-05-01', '2026-07-31', 1),
(10, 'A', 2026, '10mo A - Mayo a Julio 2026', '2026-05-01', '2026-07-31', 0);

-- ============================================================
-- 4) TABLA USUARIO (login, registro, validar/status, roles)
-- ============================================================
CREATE TABLE usuario (
    idUsuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    apPaterno VARCHAR(50) NOT NULL,
    apMaterno VARCHAR(50),
    correo VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    estado VARCHAR(10) NOT NULL DEFAULT 'activo',
    verificado TINYINT(1) NOT NULL DEFAULT 0,
    codigoVerificacion VARCHAR(6),
    rol VARCHAR(12) NOT NULL DEFAULT 'estudiante',   -- 'admin' | 'maestro' | 'estudiante'
    NL INT NULL
);

-- Cuenta del administrador (rol = admin). Ya viene activa y
-- verificada porque es quien administra el sistema.
-- Correo:      profesor@utrng.edu.mx
-- Contraseña:  Admin2026*   (cambiala luego desde la app)
INSERT INTO usuario (nombre, apPaterno, apMaterno, correo, password, estado, verificado, rol)
VALUES (
    'Abel', 'Jeronimo', 'Vargas',
    'profesor@utrng.edu.mx',
    '8d90ed647b948fa80c3c9bbf5316c78f151723f52fb9d6101f818af8afff69ec', -- SHA-256 de "Admin2026*"
    'activo', 1, 'admin'
);

-- Cuenta de ejemplo con rol = maestro (se liga a una materia mas
-- abajo). Correo: maestro@utrng.edu.mx / Contraseña: Maestro2026*
INSERT INTO usuario (nombre, apPaterno, apMaterno, correo, password, estado, verificado, rol)
VALUES (
    'Abel', 'Jeronimo', 'Vargas',
    'maestro@utrng.edu.mx',
    '0c06f18c09b42b476c662e0ec45fab6c0c23a0ee6b5feb9f583b563c9c2c5728', -- SHA-256 de "Maestro2026*"
    'activo', 1, 'maestro'
);

-- ============================================================
-- 5) TABLA ALUMNO (17 registros, ahora ligados a un periodo)
-- ============================================================
CREATE TABLE alumno (
    NL          INT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    apPaterno   VARCHAR(50)  NOT NULL,
    apMaterno   VARCHAR(50),
    idPeriodo   INT NOT NULL,
    email       VARCHAR(100),
    FOREIGN KEY (idPeriodo) REFERENCES periodo(idPeriodo)
);

-- Ahora que ya existe "alumno", conectamos el NL de usuario con su alumno real.
ALTER TABLE usuario ADD FOREIGN KEY (NL) REFERENCES alumno(NL) ON DELETE SET NULL;

-- Los 17 alumnos quedan inscritos en el periodo activo "9no A - Mayo a Julio 2026" (idPeriodo=1)
INSERT INTO alumno (NL, nombre, apPaterno, apMaterno, idPeriodo, email) VALUES
(1,  'Paola Yareni',       'Bello',     'Calixto',      1, ''),
(2,  'Mario',              'Cuevas',    'Garcia',       1, ''),
(3,  'Marco Antonio',      'De Aquino', 'Vargas',       1, ''),
(4,  'Emmanuel',           'Flores',    'Esteban',      1, ''),
(5,  'Vicente Tadeo',      'Gabriel',   'Gonzalez',     1, ''),
(6,  'Isai',               'Gutierrez', 'Zamudio',      1, ''),
(7,  'Victor',             'Jaimes',    'Vazquez',      1, ''),
(8,  'Rosalinda',          'Moreno',    'Hernandez',    1, ''),
(9,  'Deyanira',           'Pascualeño','Tlacotempa',   1, ''),
(10, 'Junior Gerardo',     'Ramirez',   'Galindo',      1, ''),
(11, 'Axel Uriel',         'Ramos',     'Lopez',        1, ''),
(12, 'Alma Delia',         'Sanchez',   'Juarez',       1, ''),
(13, 'Alex Javier',        'Santos',    'Nava',         1, ''),
(14, 'Francisco Javier',   'Silverio',  'Cuesta',       1, ''),
(15, 'Jessica Edith',      'Torito',    'Casarrubias',  1, ''),
(16, 'Iris Gabriela',      'Torres',    'Diaz',         1, ''),
(17, 'Axel Andres',        'Trinidad',  'Jimenez',      1, '');

-- ============================================================
-- 6) TABLA MATERIA (ahora con grado y ligada a un maestro)
-- ============================================================
CREATE TABLE materia (
    idMateria        INT AUTO_INCREMENT PRIMARY KEY,
    nombre           VARCHAR(100) NOT NULL,
    clave            VARCHAR(20),
    grado            INT NOT NULL,             -- 9 o 10
    idUsuarioMaestro INT NULL,
    FOREIGN KEY (idUsuarioMaestro) REFERENCES usuario(idUsuario) ON DELETE SET NULL
);

-- idUsuario 2 es la cuenta de ejemplo con rol='maestro' de arriba.
INSERT INTO materia (nombre, clave, grado, idUsuarioMaestro) VALUES
('Desarrollo de Dispositivos Inteligentes', 'DDI', 9, 2),
('Desarrollo Web Integral', 'DWI', 9, 2),
('Programacion Avanzada', 'PAV', 10, 2);

-- ============================================================
-- 7) TABLA CALIFICACION (relaciona alumno + materia + periodo)
-- Se deja VACIA a proposito: se llena con el boton "Generar
-- registros faltantes" en la pantalla de Calificaciones. Ahora
-- solo genera combinaciones donde el grado de la materia
-- coincide con el grado del periodo actual del alumno (por eso
-- ya no es posible calificar una materia de 10mo si el alumno
-- esta en un periodo de 9no).
-- ============================================================
CREATE TABLE calificacion (
    idCalificacion INT AUTO_INCREMENT PRIMARY KEY,
    NL             INT NOT NULL,
    idMateria      INT NOT NULL,
    idPeriodo      INT NOT NULL,
    p1             DOUBLE NOT NULL DEFAULT 0,
    p2             DOUBLE NOT NULL DEFAULT 0,
    p3             DOUBLE NOT NULL DEFAULT 0,
    FOREIGN KEY (NL) REFERENCES alumno(NL) ON DELETE CASCADE,
    FOREIGN KEY (idMateria) REFERENCES materia(idMateria) ON DELETE CASCADE,
    FOREIGN KEY (idPeriodo) REFERENCES periodo(idPeriodo) ON DELETE CASCADE,
    UNIQUE KEY uq_alumno_materia_periodo (NL, idMateria, idPeriodo)
);

-- Listo. Al entrar a la app y presionar "Generar registros
-- faltantes" en Calificaciones, esta tabla se llena sola,
-- respetando que el grado de la materia coincida con el grado
-- del periodo actual de cada alumno.
