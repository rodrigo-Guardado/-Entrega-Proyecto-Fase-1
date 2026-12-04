-- Ejecutar sobre la base Fase 2 ya creada. No modifica clientes, cuentas ni movimientos.
USE sistema_bancario_poo901;

INSERT IGNORE INTO cuentas (numero_cuenta, dui_cliente, tipo_cuenta, saldo, fecha_apertura, estado_cuenta)
VALUES ('CTA-000006', '04567890-1', 'AHORRO', 750.00, '2026-11-04', 'BLOQUEADA');

-- La cuenta de cliente Carlos ya existe en el conjunto de datos de Fase 2.

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    nombre_usuario VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    rol ENUM('ADMINISTRADOR', 'CAJERO', 'CLIENTE') NOT NULL,
    dui_cliente VARCHAR(10) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id_usuario),
    CONSTRAINT UK_usuarios_nombre UNIQUE (nombre_usuario),
    CONSTRAINT UK_usuarios_cliente UNIQUE (dui_cliente),
    CONSTRAINT FK_usuarios_cliente FOREIGN KEY (dui_cliente) REFERENCES clientes(dui_cliente),
    CONSTRAINT CHK_usuarios_rol_cliente CHECK (
        (rol = 'CLIENTE' AND dui_cliente IS NOT NULL) OR
        (rol IN ('ADMINISTRADOR', 'CAJERO') AND dui_cliente IS NULL)
    )
);

-- Cuentas demostrativas iniciales. INSERT IGNORE preserva las claves si el usuario ya existe.
-- admin / Admin2026!
-- cajero / Cajero2026!
-- carlos / Cliente2026!
INSERT IGNORE INTO usuarios (nombre_usuario, password_hash, rol, dui_cliente, activo) VALUES
('admin', 'pbkdf2$210000$vxSLi4YKEwTt6e6ZV2HG1A==$loFbNhfjkoNRqOpL7HVDlcy/RnfvElp28XQs/HbLKj8=', 'ADMINISTRADOR', NULL, 1),
('cajero', 'pbkdf2$210000$qA3SlC5cfA7hFQN/RApgXw==$lfW6GoNznQNO6Y0A4YRLlt0vEGQmyjjd7GtJgOiSXH8=', 'CAJERO', NULL, 1),
('carlos', 'pbkdf2$210000$IArKczmOzFKiftlHcx51wg==$JqGfFhf9Djqn+hnzF+Ujh5hSxLYSuokrddgvJ2MOzi8=', 'CLIENTE', '01234567-8', 1);
