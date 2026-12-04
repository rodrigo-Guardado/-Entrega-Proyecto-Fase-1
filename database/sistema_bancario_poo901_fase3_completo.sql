CREATE DATABASE sistema_bancario_poo901;
USE sistema_bancario_poo901;

-- creacion de tablas de la base de datos

CREATE TABLE clientes (
    dui_cliente VARCHAR(10) NOT NULL,
    nombre_completo_cliente VARCHAR(250) NOT NULL,
    correo_cliente VARCHAR(175) NOT NULL,
    direccion_cliente VARCHAR(250) NOT NULL,
    estado_cliente VARCHAR(10) NOT NULL
);

CREATE TABLE usuarios (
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

CREATE TABLE telefonos_clientes (
	id_telefono INT NOT NULL,
    dui_cliente VARCHAR(10) NOT NULL,
    telefono_cliente VARCHAR(20) NOT NULL
);

CREATE TABLE cuentas (
    numero_cuenta VARCHAR(25) NOT NULL,
    dui_cliente VARCHAR(10) NOT NULL,
    tipo_cuenta VARCHAR(15) NOT NULL,
    saldo DECIMAL(12,2) NOT NULL,
    fecha_apertura DATE NOT NULL,
    estado_cuenta VARCHAR(10) NOT NULL
);

CREATE TABLE transacciones (
    id_transaccion INT NOT NULL,
    tipo_transaccion VARCHAR(15) NOT NULL,
    monto DECIMAL(12,2) NOT NULL,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cuenta_origen VARCHAR(25) NULL,
    cuenta_destino VARCHAR(25) NULL,
    descripcion VARCHAR(250) NULL
); 

-- asignacion de llaves primarias PK

ALTER TABLE clientes ADD CONSTRAINT PK_clientes PRIMARY KEY (dui_cliente);

ALTER TABLE telefonos_clientes ADD CONSTRAINT PK_telefonos_clientes PRIMARY KEY (id_telefono);

-- id_telefono se genera automaticamente al registrar un telefono
ALTER TABLE telefonos_clientes MODIFY id_telefono INT NOT NULL AUTO_INCREMENT;

ALTER TABLE cuentas ADD CONSTRAINT PK_cuentas PRIMARY KEY (numero_cuenta);

ALTER TABLE transacciones
MODIFY id_transaccion INT NOT NULL AUTO_INCREMENT,
ADD CONSTRAINT PK_transacciones PRIMARY KEY (id_transaccion);

-- asignacion de llaves foraneas FK

-- FK de telefonos_clientes
ALTER TABLE telefonos_clientes ADD CONSTRAINT FK_telefonos_clientes FOREIGN KEY (dui_cliente) REFERENCES clientes(dui_cliente);

-- FK de cuentas
ALTER TABLE cuentas ADD CONSTRAINT FK_cuentas_clientes FOREIGN KEY (dui_cliente) REFERENCES clientes(dui_cliente);

ALTER TABLE transacciones ADD CONSTRAINT FK_transacciones_cuenta_origen FOREIGN KEY (cuenta_origen) REFERENCES cuentas(numero_cuenta);

ALTER TABLE transacciones ADD CONSTRAINT FK_transacciones_cuenta_destino FOREIGN KEY (cuenta_destino) REFERENCES cuentas(numero_cuenta);

-- asignacion de restricciones de datos

ALTER TABLE cuentas
ADD CONSTRAINT CHK_tipo_cuenta
CHECK (tipo_cuenta IN ('AHORRO', 'CORRIENTE'));

ALTER TABLE cuentas
ADD CONSTRAINT CHK_estado_cuenta
CHECK (estado_cuenta IN ('ACTIVA', 'INACTIVA', 'BLOQUEADA'));

ALTER TABLE cuentas
ADD CONSTRAINT CHK_saldo
CHECK (saldo >= 0);

ALTER TABLE transacciones
ADD CONSTRAINT CHK_transacciones_tipo
CHECK (tipo_transaccion IN ('DEPOSITO', 'RETIRO', 'TRANSFERENCIA'));

ALTER TABLE transacciones
ADD CONSTRAINT CHK_transacciones_monto
CHECK (monto > 0);

-- insersiones de datos

INSERT INTO clientes (
    dui_cliente,
    nombre_completo_cliente,
    correo_cliente,
    direccion_cliente,
    estado_cliente
)
VALUES
('01234567-8', 'Carlos Hernandez', 'carlos@gmail.com', 'San Salvador', 'ACTIVO'),
('02345678-9', 'Maria Lopez', 'maria@gmail.com', 'Soyapango', 'ACTIVO'),
('03456789-0', 'Jose Martinez', 'jose@gmail.com', 'Santa Ana', 'INACTIVO'),
('04567890-1', 'Ana Garcia', 'ana@gmail.com', 'San Miguel', 'BLOQUEADO'),
('05678901-2', 'Luis Ramirez', 'luis@gmail.com', 'Sonsonate', 'ACTIVO');

SELECT * FROM clientes;

INSERT INTO telefonos_clientes (
    id_telefono,
    dui_cliente,
    telefono_cliente
)
VALUES
(101, '01234567-8', '70123456'),
(102, '01234567-8', '71123456'),
(103, '02345678-9', '72123456'),
(104, '03456789-0', '73123456'),
(105, '04567890-1', '74123456'),
(106, '04567890-1', '75123456'),
(107, '05678901-2', '76123456');

SELECT * FROM telefonos_clientes;

INSERT INTO cuentas (
    numero_cuenta,
    dui_cliente,
    tipo_cuenta,
    saldo,
    fecha_apertura,
    estado_cuenta
)
VALUES
('CTA-000001', '01234567-8', 'AHORRO', 500.00, '2026-11-01', 'ACTIVA'),
('CTA-000002', '01234567-8', 'CORRIENTE', 1200.50, '2026-11-02', 'ACTIVA'),
('CTA-000003', '02345678-9', 'AHORRO', 850.75, '2026-11-02', 'ACTIVA'),
('CTA-000004', '03456789-0', 'CORRIENTE', 300.00, '2026-11-03', 'INACTIVA'),
('CTA-000005', '05678901-2', 'AHORRO', 1500.00, '2026-11-04', 'ACTIVA'),
('CTA-000006', '04567890-1', 'AHORRO', 750.00, '2026-11-04', 'BLOQUEADA');

SELECT * FROM cuentas;

INSERT INTO transacciones (
    tipo_transaccion,
    monto,
    fecha_hora,
    cuenta_origen,
    cuenta_destino,
    descripcion
)
VALUES
('DEPOSITO',       200.00, '2026-11-05 09:00:00', NULL,         'CTA-000001', 'Depósito de prueba'),
('RETIRO',          50.00, '2026-11-05 10:15:00', 'CTA-000001', NULL,         'Retiro de prueba'),
('TRANSFERENCIA',  100.00, '2026-11-05 11:30:00', 'CTA-000001', 'CTA-000002', 'Transferencia de prueba'),
('DEPOSITO',       300.00, '2026-11-06 08:45:00', NULL,         'CTA-000003', 'Depósito de prueba'),
('RETIRO',         125.00, '2026-11-06 14:20:00', 'CTA-000003', NULL,         'Retiro de prueba'),
('TRANSFERENCIA',  250.00, '2026-11-07 12:00:00', 'CTA-000005', 'CTA-000002', 'Transferencia de prueba');

SELECT * FROM transacciones;

-- Usuarios de demostración para el acceso web (cambiar sus claves después de la defensa).
INSERT IGNORE INTO usuarios (nombre_usuario, password_hash, rol, dui_cliente, activo) VALUES
('admin', 'pbkdf2$210000$vxSLi4YKEwTt6e6ZV2HG1A==$loFbNhfjkoNRqOpL7HVDlcy/RnfvElp28XQs/HbLKj8=', 'ADMINISTRADOR', NULL, 1),
('cajero', 'pbkdf2$210000$qA3SlC5cfA7hFQN/RApgXw==$lfW6GoNznQNO6Y0A4YRLlt0vEGQmyjjd7GtJgOiSXH8=', 'CAJERO', NULL, 1),
('carlos', 'pbkdf2$210000$IArKczmOzFKiftlHcx51wg==$JqGfFhf9Djqn+hnzF+Ujh5hSxLYSuokrddgvJ2MOzi8=', 'CLIENTE', '01234567-8', 1);


