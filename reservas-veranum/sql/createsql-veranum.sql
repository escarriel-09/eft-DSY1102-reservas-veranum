CREATE DATABASE IF NOT EXISTS veranum_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE veranum_db;

DROP TABLE IF EXISTS reserva;

CREATE TABLE reserva (
    id INT NOT NULL AUTO_INCREMENT,
    codigo_reserva VARCHAR(20) NOT NULL,
    rut_cliente INT NOT NULL,
    nombre_cliente VARCHAR(120) NOT NULL,
    noches INT NOT NULL,
    tarifa_base INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    tipo_habitacion VARCHAR(20) NOT NULL,
    incluye_desayuno BOOLEAN NULL,
    acceso_spa BOOLEAN NULL,
    cantidad_huespedes INT NULL,
    CONSTRAINT pk_reserva PRIMARY KEY (id),
    CONSTRAINT uq_reserva_codigo UNIQUE (codigo_reserva),
    CONSTRAINT chk_reserva_rut CHECK (rut_cliente > 0),
    CONSTRAINT chk_reserva_noches CHECK (noches > 0),
    CONSTRAINT chk_reserva_tarifa CHECK (tarifa_base > 0),
    CONSTRAINT chk_reserva_estado CHECK (estado IN ('ACTIVO', 'PENDIENTE', 'CANCELADO')),
    CONSTRAINT chk_reserva_tipo CHECK (tipo_habitacion IN ('ESTANDAR', 'SUITE')),
    CONSTRAINT chk_reserva_huespedes CHECK (cantidad_huespedes IS NULL OR (cantidad_huespedes BETWEEN 1 AND 6))
);

INSERT INTO reserva (codigo_reserva, rut_cliente, nombre_cliente, noches, tarifa_base, estado, tipo_habitacion, incluye_desayuno, acceso_spa, cantidad_huespedes) VALUES
('VER-1001', 12345678, 'Camila Rojas', 3, 55000, 'ACTIVO', 'ESTANDAR', TRUE, NULL, NULL),
('VER-1002', 15987654, 'Matías Soto', 2, 110000, 'PENDIENTE', 'SUITE', NULL, TRUE, 2),
('VER-1003', 18456123, 'Fernanda Díaz', 4, 55000, 'CANCELADO', 'ESTANDAR', FALSE, NULL, NULL);