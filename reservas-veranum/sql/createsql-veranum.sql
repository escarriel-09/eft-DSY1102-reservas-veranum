CREATE DATABASE IF NOT EXISTS veranum_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE veranum_db;

DROP TABLE IF EXISTS reserva;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS tipo_habitacion;



-- 1. CREACIÓN DE TABLAS (Solo columnas y tipos de datos)


CREATE TABLE tipo_habitacion (
    id_tipo INT NOT NULL,
    nombre_tipo VARCHAR(20) NOT NULL,
    descripcion VARCHAR(100) NOT NULL
);

CREATE TABLE cliente (
    rut_cliente VARCHAR(15) NOT NULL,
    nombre_cliente VARCHAR(120) NOT NULL
);

CREATE TABLE reserva (
    id INT NOT NULL,
    codigo_reserva VARCHAR(20) NOT NULL,
    id_tipo INT NOT NULL,
    rut_cliente VARCHAR(15) NOT NULL,
    noches INT NOT NULL,
    tarifa_base INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'CONFIRMADA',


    -- Atributo especifico de Habitación Estándar
    incluye_desayuno BOOLEAN NULL,


    -- Atributos especificos de Suite Ejecutiva
    acceso_spa BOOLEAN NULL,
    cantidad_huespedes INT NULL


);


-- 2. CLAVES PRIMARIAS Y AUTOINCREMENTO (ALTER TABLE)

ALTER TABLE tipo_habitacion
    ADD CONSTRAINT pk_tipo_habitacion PRIMARY KEY (id_tipo);

ALTER TABLE cliente
    ADD CONSTRAINT pk_cliente PRIMARY KEY (rut_cliente);

ALTER TABLE reserva
    ADD CONSTRAINT pk_reserva PRIMARY KEY (id);

ALTER TABLE reserva
    MODIFY COLUMN id INT NOT NULL AUTO_INCREMENT;


-- 3. CLAVES FORÁNEAS (FK)
ALTER TABLE reserva
    ADD CONSTRAINT fk_reserva_tipo
    FOREIGN KEY (id_tipo) REFERENCES tipo_habitacion (id_tipo);

ALTER TABLE reserva
    ADD CONSTRAINT fk_reserva_cliente
    FOREIGN KEY (rut_cliente) REFERENCES cliente (rut_cliente);


-- 4. RESTRICCIONES DE UNICIDAD Y VALIDACIÓN (UN / CK)

ALTER TABLE tipo_habitacion
    ADD CONSTRAINT uq_tipo_habitacion_nombre UNIQUE (nombre_tipo);

ALTER TABLE reserva
    ADD CONSTRAINT uq_reserva_codigo UNIQUE (codigo_reserva);

ALTER TABLE reserva
    ADD CONSTRAINT chk_reserva_noches CHECK (noches > 0);

ALTER TABLE reserva
    ADD CONSTRAINT chk_reserva_tarifa CHECK (tarifa_base > 0);

ALTER TABLE reserva
    ADD CONSTRAINT chk_reserva_estado CHECK (estado IN ('CONFIRMADA', 'CHECK_IN', 'CANCELADA'));

ALTER TABLE reserva
    ADD CONSTRAINT chk_reserva_huespedes CHECK (cantidad_huespedes IS NULL OR (cantidad_huespedes BETWEEN 1 AND 6));


-- (Apartado de inserción de datos.)

-- 1. Primero las tablas: (catalogo y clientes)
INSERT INTO tipo_habitacion (id_tipo, nombre_tipo, descripcion) VALUES
(1, 'ESTANDAR', 'Habitación estándar individual o doble'),
(2, 'SUITE', 'Suite ejecutiva de lujo con acceso opcional a Spa');

INSERT INTO cliente (rut_cliente, nombre_cliente) VALUES
('12.345.678-9', 'Camila Rojas'),
('15.987.654-3', 'Matías Soto'),
('18.456.123-K', 'Fernanda Díaz');

-- 2. Luego la tabla reservas
INSERT INTO reserva (codigo_reserva, id_tipo, rut_cliente, noches, tarifa_base, estado, incluye_desayuno, acceso_spa, cantidad_huespedes)VALUES
('VER-1001', 1, '12.345.678-9', 3, 55000, 'CONFIRMADA', TRUE, NULL, NULL),
('VER-1002', 2, '15.987.654-3', 2, 110000, 'CHECK_IN', NULL, TRUE, 2),
('VER-1003', 1, '18.456.123-K', 4, 55000, 'CONFIRMADA', FALSE, NULL, NULL);