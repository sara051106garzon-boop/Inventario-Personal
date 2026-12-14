-- Script SQL para crear la base de datos y la tabla de personas.
-- Motor: MySQL 8
-- Ejecutar con: mysql -u root -p < database/inventario_personal.sql

CREATE DATABASE IF NOT EXISTS inventario_personal
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE inventario_personal;

SET NAMES utf8mb4;

DROP TABLE IF EXISTS persona;

CREATE TABLE persona (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    nombres           VARCHAR(100) NOT NULL,
    apellidos         VARCHAR(100) NOT NULL,
    identificacion    VARCHAR(20)  NOT NULL,
    fecha_nacimiento  DATE         NOT NULL,
    ciudad            VARCHAR(30)  NOT NULL,
    estado            VARCHAR(10)  NOT NULL DEFAULT 'ACTIVA',
    foto              LONGBLOB     NULL,
    foto_nombre       VARCHAR(150) NULL,
    foto_tipo         VARCHAR(100) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_persona_identificacion UNIQUE (identificacion),
    CONSTRAINT ck_persona_estado CHECK (estado IN ('ACTIVA', 'INACTIVA')),
    CONSTRAINT ck_persona_ciudad CHECK (ciudad IN (
        'BOGOTA', 'MEDELLIN', 'CALI', 'BARRANQUILLA', 'CARTAGENA',
        'BUCARAMANGA', 'PEREIRA', 'MANIZALES', 'CUCUTA', 'SANTA_MARTA'
    ))
);

-- Datos de ejemplo (personas activas e inactivas)
INSERT INTO persona (nombres, apellidos, identificacion, fecha_nacimiento, ciudad, estado) VALUES
('Laura Camila', 'Gómez Rojas', '1002345678', '1995-03-14', 'BOGOTA', 'ACTIVA'),
('Juan David', 'Martínez Pérez', '1023456789', '1988-07-22', 'MEDELLIN', 'ACTIVA'),
('Valentina', 'Rodríguez Castro', '1034567890', '1999-11-05', 'CALI', 'INACTIVA'),
('Andrés Felipe', 'López Vargas', '1045678901', '1992-01-30', 'BARRANQUILLA', 'ACTIVA'),
('Sofía', 'Hernández Díaz', '1056789012', '2000-09-18', 'CARTAGENA', 'ACTIVA'),
('Carlos Mario', 'Ramírez Ospina', '1067890123', '1985-06-09', 'PEREIRA', 'INACTIVA');
