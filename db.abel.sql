-- ============================================================
-- SETUP v3: CARRERAS + CICLO ESCOLAR + CUATRIMESTRE (14 tablas)
--
--   mysql -u root -p < bd_setup_v3_carreras.sql
--
-- OJO: DROP y CREATE de una sola vez. Es un setup limpio.
--
-- Que cambia respecto a la v2 (bd_setup_completo.sql, 5 tablas):
--   - El "periodo" viejo mezclaba grado+grupo+anio en una sola
--     fila de texto. Ahora se parte en piezas reutilizables:
--     ciclo_escolar, carrera, cuatrimestre y grupo son catalogos
--     independientes; "periodo" solo los combina (una oferta
--     concreta: esta carrera, este cuatrimestre, este grupo,
--     en este ciclo escolar).
--   - "alumno" ya no apunta directo a un periodo: ahora hay
--     "inscripcion" (alumno + periodo), asi un alumno puede
--     tener historial de inscripciones en varios periodos.
--   - "materia" es un catalogo generico (nombre, clave). A que
--     carrera y cuatrimestre pertenece se define en
--     "plan_estudios" (malla curricular), no en la materia misma
--     -> la misma materia se puede reusar en otra carrera si hace
--     falta, sin duplicar el registro.
--   - "grupo_materia" es la clase real: una materia del plan de
--     estudios, ofrecida en un periodo concreto, con un maestro
--     asignado. "calificacion" ya no apunta a materia+periodo
--     por separado, apunta a ese grupo_materia.
--   - "maestro" separa los datos de perfil (especialidad, cedula)
--     de "usuario" (que sigue siendo solo login+rol).
--   - "rol" pasa de ser texto libre en usuario.rol a catalogo,
--     para evitar typos como 'maestr@' colandose.
-- ============================================================

CREATE DATABASE IF NOT EXISTS cal_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

CREATE USER IF NOT EXISTS 'appjsp'@'localhost' IDENTIFIED BY 'AppJsp2026*';
ALTER USER 'appjsp'@'localhost' IDENTIFIED BY 'AppJsp2026*';
GRANT ALL PRIVILEGES ON cal_db.* TO 'appjsp'@'localhost';
FLUSH PRIVILEGES;

USE cal_db;

-- Orden de borrado: primero las que dependen de otras.
DROP TABLE IF EXISTS calificacion;
DROP TABLE IF EXISTS grupo_materia;
DROP TABLE IF EXISTS plan_estudios;
DROP TABLE IF EXISTS inscripcion;
DROP TABLE IF EXISTS maestro;
DROP TABLE IF EXISTS materia;
DROP TABLE IF EXISTS alumno;
DROP TABLE IF EXISTS usuario;
DROP TABLE IF EXISTS periodo;
DROP TABLE IF EXISTS rol;
DROP TABLE IF EXISTS grupo;
DROP TABLE IF EXISTS cuatrimestre;
DROP TABLE IF EXISTS carrera;
DROP TABLE IF EXISTS ciclo_escolar;

-- ============================================================
-- 1) CATALOGOS BASE
-- ============================================================

CREATE TABLE ciclo_escolar (
    idCicloEscolar INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(20) NOT NULL UNIQUE,   -- '2025-2026'
    fechaInicio    DATE NOT NULL,
    fechaFin       DATE NOT NULL,
    activo         TINYINT(1) NOT NULL DEFAULT 0
);

CREATE TABLE carrera (
    idCarrera          INT AUTO_INCREMENT PRIMARY KEY,
    nombre              VARCHAR(100) NOT NULL,
    clave               VARCHAR(20) NOT NULL UNIQUE,   -- 'ISW', 'TICS'
    cuatrimestresTotal  INT NOT NULL DEFAULT 9
);

CREATE TABLE cuatrimestre (
    idCuatrimestre INT AUTO_INCREMENT PRIMARY KEY,
    numero         INT NOT NULL UNIQUE   -- 1..10
);

CREATE TABLE grupo (
    idGrupo INT AUTO_INCREMENT PRIMARY KEY,
    letra   VARCHAR(1) NOT NULL UNIQUE   -- 'A', 'B', 'C'
);

CREATE TABLE rol (
    idRol  INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(12) NOT NULL UNIQUE   -- 'admin' | 'maestro' | 'estudiante'
);

INSERT INTO ciclo_escolar (nombre, fechaInicio, fechaFin, activo) VALUES
('2025-2026', '2025-09-01', '2026-08-31', 1);

INSERT INTO carrera (nombre, clave, cuatrimestresTotal) VALUES
('Ingenieria en Software', 'ISW', 9),
('Tecnologias de la Informacion', 'TICS', 9);

INSERT INTO cuatrimestre (numero) VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9);

INSERT INTO grupo (letra) VALUES ('A'), ('B');

INSERT INTO rol (nombre) VALUES ('admin'), ('maestro'), ('estudiante');

-- ============================================================
-- 2) PERIODO: una oferta concreta (ciclo + carrera + cuatri + grupo)
-- ============================================================
CREATE TABLE periodo (
    idPeriodo      INT AUTO_INCREMENT PRIMARY KEY,
    idCicloEscolar INT NOT NULL,
    idCarrera      INT NOT NULL,
    idCuatrimestre INT NOT NULL,
    idGrupo        INT NOT NULL,
    fechaInicio    DATE NOT NULL,
    fechaFin       DATE NOT NULL,
    activo         TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (idCicloEscolar) REFERENCES ciclo_escolar(idCicloEscolar),
    FOREIGN KEY (idCarrera)      REFERENCES carrera(idCarrera),
    FOREIGN KEY (idCuatrimestre) REFERENCES cuatrimestre(idCuatrimestre),
    FOREIGN KEY (idGrupo)        REFERENCES grupo(idGrupo),
    UNIQUE KEY uq_periodo (idCicloEscolar, idCarrera, idCuatrimestre, idGrupo)
);

-- CORREGIDO: la lista de asistencia a CIATEC y el horario reales
-- confirman que estos alumnos son de 8vo A (tutor Fidencio Meneses
-- Garcia), no de 9no A como decia la version anterior del script.
-- 8vo A y 8vo B de ISW, ambos activos en el ciclo 2025-2026.
INSERT INTO periodo (idCicloEscolar, idCarrera, idCuatrimestre, idGrupo, fechaInicio, fechaFin, activo) VALUES
(1, 1, 8, 1, '2026-05-01', '2026-07-31', 1),
(1, 1, 8, 2, '2026-05-01', '2026-07-31', 1);

-- ============================================================
-- 3) USUARIO (login) Y PERFILES
-- ============================================================
CREATE TABLE usuario (
    idUsuario          INT AUTO_INCREMENT PRIMARY KEY,
    nombre             VARCHAR(50) NOT NULL,
    apPaterno          VARCHAR(50) NOT NULL,
    apMaterno          VARCHAR(50),
    correo             VARCHAR(100) NOT NULL UNIQUE,
    password           VARCHAR(255) NOT NULL,
    estado             VARCHAR(10) NOT NULL DEFAULT 'activo',
    verificado         TINYINT(1) NOT NULL DEFAULT 0,
    codigoVerificacion VARCHAR(6),
    idRol              INT NOT NULL,
    NL                 INT NULL,
    FOREIGN KEY (idRol) REFERENCES rol(idRol)
);

CREATE TABLE alumno (
    NL        INT PRIMARY KEY,
    nombre    VARCHAR(100) NOT NULL,
    apPaterno VARCHAR(50)  NOT NULL,
    apMaterno VARCHAR(50),
    email     VARCHAR(100),
    idCarrera INT NOT NULL,      -- carrera "de origen" del alumno
    FOREIGN KEY (idCarrera) REFERENCES carrera(idCarrera)
);

ALTER TABLE usuario ADD FOREIGN KEY (NL) REFERENCES alumno(NL) ON DELETE SET NULL;

CREATE TABLE maestro (
    idUsuario    INT PRIMARY KEY,
    especialidad VARCHAR(100),
    cedula       VARCHAR(20),
    FOREIGN KEY (idUsuario) REFERENCES usuario(idUsuario) ON DELETE CASCADE
);

-- Admin
INSERT INTO usuario (nombre, apPaterno, apMaterno, correo, password, estado, verificado, idRol)
VALUES ('Abel', 'Jeronimo', 'Vargas', 'profesor@utrng.edu.mx',
        '8d90ed647b948fa80c3c9bbf5316c78f151723f52fb9d6101f818af8afff69ec',
        'activo', 1, (SELECT idRol FROM rol WHERE nombre='admin'));

-- Maestro
INSERT INTO usuario (nombre, apPaterno, apMaterno, correo, password, estado, verificado, idRol)
VALUES ('Abel', 'Jeronimo', 'Vargas', 'maestro@utrng.edu.mx',
        '0c06f18c09b42b476c662e0ec45fab6c0c23a0ee6b5feb9f583b563c9c2c5728',
        'activo', 1, (SELECT idRol FROM rol WHERE nombre='maestro'));

INSERT INTO maestro (idUsuario, especialidad, cedula)
SELECT idUsuario, 'Desarrollo de software', 'CED-0001' FROM usuario WHERE correo='maestro@utrng.edu.mx';

-- Maestros del horario real de 8vo A (ver horario CIATEC).
-- Contrasena de los 3 (temporal, para que puedan entrar de una vez): Maestro2026*
INSERT INTO usuario (nombre, apPaterno, apMaterno, correo, password, estado, verificado, idRol) VALUES
('Fidencio', 'Meneses', 'Garcia', 'fidencio.meneses@utrng.edu.mx',
 '0c06f18c09b42b476c662e0ec45fab6c0c23a0ee6b5feb9f583b563c9c2c5728', 'activo', 1, (SELECT idRol FROM rol WHERE nombre='maestro')),
('Jose Juan', 'Martinez', 'Toledo', 'josejuan.martinez@utrng.edu.mx',
 '0c06f18c09b42b476c662e0ec45fab6c0c23a0ee6b5feb9f583b563c9c2c5728', 'activo', 1, (SELECT idRol FROM rol WHERE nombre='maestro')),
('Odilia', 'Cruz', 'Villegas', 'odilia.cruz@utrng.edu.mx',
 '0c06f18c09b42b476c662e0ec45fab6c0c23a0ee6b5feb9f583b563c9c2c5728', 'activo', 1, (SELECT idRol FROM rol WHERE nombre='maestro'));

INSERT INTO maestro (idUsuario, especialidad, cedula)
SELECT idUsuario, 'Bases de datos / Gestion de proyectos', '' FROM usuario WHERE correo='fidencio.meneses@utrng.edu.mx';
INSERT INTO maestro (idUsuario, especialidad, cedula)
SELECT idUsuario, 'Idiomas', '' FROM usuario WHERE correo='josejuan.martinez@utrng.edu.mx';
INSERT INTO maestro (idUsuario, especialidad, cedula)
SELECT idUsuario, 'Desarrollo humano y de equipos', '' FROM usuario WHERE correo='odilia.cruz@utrng.edu.mx';

-- 17 alumnos, todos de la carrera ISW (idCarrera=1)
INSERT INTO alumno (NL, nombre, apPaterno, apMaterno, email, idCarrera) VALUES
(1,  'Paola Yareni',       'Bello',     'Calixto',      '', 1),
(2,  'Mario',              'Cuevas',    'Garcia',       '', 1),
(3,  'Marco Antonio',      'De Aquino', 'Vargas',       '', 1),
(4,  'Emmanuel',           'Flores',    'Esteban',      '', 1),
(5,  'Vicente Tadeo',      'Gabriel',   'Gonzalez',     '', 1),
(6,  'Isai',               'Gutierrez', 'Zamudio',      '', 1),
(7,  'Victor',             'Jaimes',    'Vazquez',      '', 1),
(8,  'Rosalinda',          'Moreno',    'Hernandez',    '', 1),
(9,  'Deyanira',           'Pascualeño','Tlacotempa',   '', 1),
(10, 'Junior Gerardo',     'Ramirez',   'Galindo',      '', 1),
(11, 'Axel Uriel',         'Ramos',     'Lopez',        '', 1),
(12, 'Alma Delia',         'Sanchez',   'Juarez',       '', 1),
(13, 'Alex Javier',        'Santos',    'Nava',         '', 1),
(14, 'Francisco Javier',   'Silverio',  'Cuesta',       '', 1),
(15, 'Jessica Edith',      'Torito',    'Casarrubias',  '', 1),
(16, 'Iris Gabriela',      'Torres',    'Diaz',         '', 1),
(17, 'Axel Andres',        'Trinidad',  'Jimenez',      '', 1);

-- 8 alumnos mas, tomados de la lista de asistencia a CIATEC (grupo
-- 5A, tutor Faustino Tecolapa Tixteco). Se asume carrera ISW (1)
-- por no venir especificada en la lista; ajustar si corresponde a
-- otra carrera.
INSERT INTO alumno (NL, nombre, apPaterno, apMaterno, email, idCarrera) VALUES
(18, 'Ivet',                 'Garcia',      'Chino',      '', 1),
(19, 'Guadalupe Lizbet',     'Leon',        'Alvarado',   '', 1),
(20, 'Cindy Jesenia',        'Luna',        'Sanchez',    '', 1),
(21, 'Marco Antonio',        'Melchor',     'Garcia',     '', 1),
(22, 'Virginia',             'Nazario',     'Riqueno',    '', 1),
(23, 'Louis Angel',          'Sanchez',     'Rodriguez',  '', 1),
(24, 'Maria Guadalupe',      'Torreblanca', 'Pileno',     '', 1),
(25, 'Benjamin',             'Vargas',      'Reynoso',    '', 1);

-- ============================================================
-- 4) INSCRIPCION: liga alumno <-> periodo (con historial)
-- ============================================================
CREATE TABLE inscripcion (
    idInscripcion   INT AUTO_INCREMENT PRIMARY KEY,
    NL              INT NOT NULL,
    idPeriodo       INT NOT NULL,
    fechaInscripcion DATE NOT NULL DEFAULT (CURRENT_DATE),
    FOREIGN KEY (NL) REFERENCES alumno(NL) ON DELETE CASCADE,
    FOREIGN KEY (idPeriodo) REFERENCES periodo(idPeriodo) ON DELETE CASCADE,
    UNIQUE KEY uq_alumno_periodo (NL, idPeriodo)
);

-- Los primeros 17 quedan inscritos en el 8vo A (idPeriodo=1)
INSERT INTO inscripcion (NL, idPeriodo)
SELECT NL, 1 FROM alumno WHERE NL BETWEEN 1 AND 17;

-- Periodo 5to A (grupo de los 8 alumnos nuevos, tutor Faustino
-- Tecolapa Tixteco). Reusa el catalogo de grupo 'A' (idGrupo=1).
INSERT INTO periodo (idCicloEscolar, idCarrera, idCuatrimestre, idGrupo, fechaInicio, fechaFin, activo) VALUES
(1, 1, 5, 1, '2026-05-01', '2026-07-31', 1);

-- Los 8 alumnos nuevos quedan inscritos en el 5to A
INSERT INTO inscripcion (NL, idPeriodo)
SELECT NL, (SELECT idPeriodo FROM periodo WHERE idCuatrimestre=5 AND idGrupo=1 AND idCarrera=1)
FROM alumno WHERE NL BETWEEN 18 AND 25;

-- ============================================================
-- 5) MATERIA (catalogo generico) + PLAN_ESTUDIOS (malla)
-- ============================================================
CREATE TABLE materia (
    idMateria INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(100) NOT NULL,
    clave     VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE plan_estudios (
    idPlan         INT AUTO_INCREMENT PRIMARY KEY,
    idCarrera      INT NOT NULL,
    idCuatrimestre INT NOT NULL,
    idMateria      INT NOT NULL,
    FOREIGN KEY (idCarrera)      REFERENCES carrera(idCarrera),
    FOREIGN KEY (idCuatrimestre) REFERENCES cuatrimestre(idCuatrimestre),
    FOREIGN KEY (idMateria)      REFERENCES materia(idMateria),
    UNIQUE KEY uq_plan (idCarrera, idCuatrimestre, idMateria)
);

INSERT INTO materia (nombre, clave) VALUES
('Desarrollo de Dispositivos Inteligentes', 'DDI'),
('Desarrollo Web Integral', 'DWI'),
('Extraccion del Conocimiento en Base de Datos', 'ECBD'),
('Administracion de Proyectos de TI', 'APTI'),
('Ingles VIII', 'ING8'),
('Direccion de Equipos de Alto Rendimiento', 'DEAR'),
('Tutoria', 'TUT');

-- Las 7 pertenecen al 8vo cuatrimestre de ISW (horario real de 8vo A)
INSERT INTO plan_estudios (idCarrera, idCuatrimestre, idMateria) VALUES
(1, 8, 1),
(1, 8, 2),
(1, 8, 3),
(1, 8, 4),
(1, 8, 5),
(1, 8, 6),
(1, 8, 7);

-- ============================================================
-- 6) GRUPO_MATERIA: la clase real (materia + periodo + maestro)
-- ============================================================
CREATE TABLE grupo_materia (
    idGrupoMateria   INT AUTO_INCREMENT PRIMARY KEY,
    idMateria        INT NOT NULL,
    idPeriodo        INT NOT NULL,
    idUsuarioMaestro INT NULL,
    FOREIGN KEY (idMateria) REFERENCES materia(idMateria),
    FOREIGN KEY (idPeriodo) REFERENCES periodo(idPeriodo),
    FOREIGN KEY (idUsuarioMaestro) REFERENCES usuario(idUsuario) ON DELETE SET NULL,
    UNIQUE KEY uq_grupo_materia (idMateria, idPeriodo)
);

-- Las 7 materias del horario real, ofrecidas en el periodo 8vo A
-- (idPeriodo=1), cada una con el maestro que aparece en el horario.
INSERT INTO grupo_materia (idMateria, idPeriodo, idUsuarioMaestro) VALUES
((SELECT idMateria FROM materia WHERE clave='DDI'),  1, (SELECT idUsuario FROM usuario WHERE correo='maestro@utrng.edu.mx')),
((SELECT idMateria FROM materia WHERE clave='DWI'),  1, (SELECT idUsuario FROM usuario WHERE correo='maestro@utrng.edu.mx')),
((SELECT idMateria FROM materia WHERE clave='ECBD'), 1, (SELECT idUsuario FROM usuario WHERE correo='fidencio.meneses@utrng.edu.mx')),
((SELECT idMateria FROM materia WHERE clave='APTI'), 1, (SELECT idUsuario FROM usuario WHERE correo='fidencio.meneses@utrng.edu.mx')),
((SELECT idMateria FROM materia WHERE clave='ING8'), 1, (SELECT idUsuario FROM usuario WHERE correo='josejuan.martinez@utrng.edu.mx')),
((SELECT idMateria FROM materia WHERE clave='DEAR'), 1, (SELECT idUsuario FROM usuario WHERE correo='odilia.cruz@utrng.edu.mx')),
((SELECT idMateria FROM materia WHERE clave='TUT'),  1, (SELECT idUsuario FROM usuario WHERE correo='fidencio.meneses@utrng.edu.mx'));

-- ============================================================
-- 7) CALIFICACION: alumno + grupo_materia (clase concreta)
-- Se llena con "Generar registros faltantes", igual que antes.
-- ============================================================
CREATE TABLE calificacion (
    idCalificacion INT AUTO_INCREMENT PRIMARY KEY,
    NL             INT NOT NULL,
    idGrupoMateria INT NOT NULL,
    p1             DOUBLE NOT NULL DEFAULT 0,
    p2             DOUBLE NOT NULL DEFAULT 0,
    p3             DOUBLE NOT NULL DEFAULT 0,
    FOREIGN KEY (NL) REFERENCES alumno(NL) ON DELETE CASCADE,
    FOREIGN KEY (idGrupoMateria) REFERENCES grupo_materia(idGrupoMateria) ON DELETE CASCADE,
    UNIQUE KEY uq_alumno_clase (NL, idGrupoMateria)
);

-- ============================================================
-- 8) CUENTAS DE ALUMNO (login) - pedidas de forma explicita:
--    Marco Antonio De Aquino Vargas (NL=3) ya validado por el
--    admin, contrasena 123456, para que pueda entrar de una vez.
--    El resto de alumnos nuevos (NL 18-25) quedan con cuenta
--    creada pero SIN validar (verificado=0), pendientes de que
--    el admin las valide desde Usuarios.jsp (boton "Validar
--    cuenta", agregado en esta correccion).
-- ============================================================

-- Marco: verificado=1 -> ya puede iniciar sesion sin pasar por
-- el correo de verificacion.
INSERT INTO usuario (nombre, apPaterno, apMaterno, correo, password, estado, verificado, idRol, NL) VALUES
('Marco Antonio', 'De Aquino', 'Vargas', 'marco.deaquino@alumno.utrng.edu.mx',
 '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'activo', 1,
 (SELECT idRol FROM rol WHERE nombre='estudiante'), 3);

-- Los 8 alumnos nuevos: misma contrasena temporal 123456, pero
-- verificado=0 (pendientes de validacion por el admin).
INSERT INTO usuario (nombre, apPaterno, apMaterno, correo, password, estado, verificado, idRol, NL) VALUES
('Ivet',             'Garcia',      'Chino',      'ivet.garcia@alumno.utrng.edu.mx',        '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'activo', 0, (SELECT idRol FROM rol WHERE nombre='estudiante'), 18),
('Guadalupe Lizbet', 'Leon',        'Alvarado',   'guadalupe.leon@alumno.utrng.edu.mx',      '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'activo', 0, (SELECT idRol FROM rol WHERE nombre='estudiante'), 19),
('Cindy Jesenia',    'Luna',        'Sanchez',    'cindy.luna@alumno.utrng.edu.mx',          '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'activo', 0, (SELECT idRol FROM rol WHERE nombre='estudiante'), 20),
('Marco Antonio',    'Melchor',     'Garcia',     'marco.melchor@alumno.utrng.edu.mx',       '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'activo', 0, (SELECT idRol FROM rol WHERE nombre='estudiante'), 21),
('Virginia',         'Nazario',     'Riqueno',    'virginia.nazario@alumno.utrng.edu.mx',    '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'activo', 0, (SELECT idRol FROM rol WHERE nombre='estudiante'), 22),
('Louis Angel',      'Sanchez',     'Rodriguez',  'louis.sanchez@alumno.utrng.edu.mx',       '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'activo', 0, (SELECT idRol FROM rol WHERE nombre='estudiante'), 23),
('Maria Guadalupe',  'Torreblanca', 'Pileno',     'maria.torreblanca@alumno.utrng.edu.mx',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'activo', 0, (SELECT idRol FROM rol WHERE nombre='estudiante'), 24),
('Benjamin',         'Vargas',      'Reynoso',    'benjamin.vargas@alumno.utrng.edu.mx',     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'activo', 0, (SELECT idRol FROM rol WHERE nombre='estudiante'), 25);

-- Listo. El equivalente al viejo "Generar registros faltantes":
-- generar una calificacion por cada (alumno inscrito en el periodo)
-- x (grupo_materia de ese mismo periodo) que todavia no exista.
--
-- INSERT INTO calificacion (NL, idGrupoMateria)
-- SELECT i.NL, gm.idGrupoMateria
-- FROM inscripcion i
-- JOIN grupo_materia gm ON gm.idPeriodo = i.idPeriodo
-- LEFT JOIN calificacion c ON c.NL = i.NL AND c.idGrupoMateria = gm.idGrupoMateria
-- WHERE c.idCalificacion IS NULL;
