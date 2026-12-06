CREATE DATABASE IF NOT EXISTS luzescena_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE luzescena_db;

CREATE TABLE IF NOT EXISTS organizadores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(10) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_organizador_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$')
);

CREATE TABLE IF NOT EXISTS reservas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(10) NOT NULL UNIQUE,
    descripcion VARCHAR(255) NOT NULL,
    jornadas INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    organizador_id BIGINT NOT NULL,
    creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_reserva_codigo CHECK (codigo REGEXP '^LUZ-[0-9]{4}$'),
    CONSTRAINT chk_reserva_jornadas CHECK (jornadas BETWEEN 1 AND 100),
    CONSTRAINT chk_reserva_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT fk_reservas_organizador
        FOREIGN KEY (organizador_id) REFERENCES organizadores(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS focos_led (
    reserva_id BIGINT PRIMARY KEY,
    potencia_watts INT NOT NULL,
    tipo_montaje VARCHAR(20) NOT NULL,
    CONSTRAINT chk_foco_potencia CHECK (potencia_watts BETWEEN 1 AND 500),
    CONSTRAINT chk_foco_montaje CHECK (tipo_montaje IN ('Básico', 'Reforzado')),
    CONSTRAINT fk_focos_led_reserva
        FOREIGN KEY (reserva_id) REFERENCES reservas(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS proyectores (
    reserva_id BIGINT PRIMARY KEY,
    resolucion VARCHAR(20) NOT NULL,
    tipo_soporte VARCHAR(20) NOT NULL,
    CONSTRAINT chk_proyector_resolucion CHECK (resolucion IN ('HD', 'Full HD')),
    CONSTRAINT chk_proyector_soporte CHECK (tipo_soporte IN ('Mesa', 'Trípode')),
    CONSTRAINT fk_proyectores_reserva
        FOREIGN KEY (reserva_id) REFERENCES reservas(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

INSERT IGNORE INTO organizadores (codigo, nombre, correo) VALUES
    ('ENT-0001', 'Productora Aurora SpA', 'contacto@auroraprod.cl'),
    ('ENT-0002', 'Eventos Sur Ltda.', 'reservas@eventossur.cl');

INSERT IGNORE INTO reservas (codigo, descripcion, jornadas, estado, organizador_id)
SELECT 'LUZ-0001', 'Iluminación escenario principal', 2, 'Pendiente', id
FROM organizadores WHERE codigo = 'ENT-0001';

INSERT IGNORE INTO focos_led (reserva_id, potencia_watts, tipo_montaje)
SELECT id, 10, 'Reforzado'
FROM reservas WHERE codigo = 'LUZ-0001';

INSERT IGNORE INTO reservas (codigo, descripcion, jornadas, estado, organizador_id)
SELECT 'LUZ-0002', 'Proyección pantalla central', 3, 'En proceso', id
FROM organizadores WHERE codigo = 'ENT-0002';

INSERT IGNORE INTO proyectores (reserva_id, resolucion, tipo_soporte)
SELECT id, 'Full HD', 'Trípode'
FROM reservas WHERE codigo = 'LUZ-0002';
