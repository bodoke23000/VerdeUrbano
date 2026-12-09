CREATE DATABASE IF NOT EXISTS verdeurbano
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'alumno_java'@'localhost'
  IDENTIFIED BY 'DUOC2026';

GRANT SELECT, INSERT, UPDATE, DELETE
ON verdeurbano.*
TO 'alumno_java'@'localhost';

USE verdeurbano;

DROP TABLE IF EXISTS poda;
DROP TABLE IF EXISTS riego;
DROP TABLE IF EXISTS orden_jardineria;
DROP TABLE IF EXISTS solicitante;

CREATE TABLE solicitante (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    codigo  VARCHAR(8)   NOT NULL UNIQUE,
    nombre  VARCHAR(100) NOT NULL,
    correo  VARCHAR(100) NOT NULL
);

CREATE TABLE orden_jardineria (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    id_tipo          INT          NOT NULL,
    codigo           VARCHAR(8)   NOT NULL UNIQUE,
    descripcion      VARCHAR(255) NOT NULL,
    cantidad_visitas INT          NOT NULL,
    estado           VARCHAR(20)  NOT NULL DEFAULT 'Pendiente',
    id_solicitante   INT          NOT NULL,
    plantas          INT,
    altura           VARCHAR(10),
    sistema          VARCHAR(15),
    sector           VARCHAR(15),
    CONSTRAINT fk_orden_solicitante FOREIGN KEY (id_solicitante) REFERENCES solicitante(id)
);

INSERT INTO solicitante (codigo, nombre, correo) VALUES
('ENT-0001', 'Laura Vega',   'laura.vega@gmail.com'),
('ENT-0002', 'Carlos Muñoz', 'carlos.munoz@outlook.com'),
('ENT-0003', 'Ana Soto',     'ana.soto@gmail.com'),
('ENT-0004', 'Pedro Rojas',  'pedro.rojas@yahoo.com');

INSERT INTO orden_jardineria (id_tipo, codigo, descripcion, cantidad_visitas, estado, id_solicitante, plantas, altura, sistema, sector) VALUES
(1, 'JAR-0001', 'Poda de arbustos del jardín trasero', 2, 'Pendiente',  1, 10,   'Alta', NULL,        NULL),
(2, 'JAR-0002', 'Riego sistema aspersión patio',        3, 'En proceso', 2, NULL, NULL,   'Aspersion', 'Exterior'),
(1, 'JAR-0003', 'Poda de setos frontales',              1, 'Finalizada', 3, 5,    'Baja', NULL,        NULL),
(2, 'JAR-0004', 'Riego goteo sector interior',          2, 'Pendiente',  4, NULL, NULL,   'Goteo',     'Interior');