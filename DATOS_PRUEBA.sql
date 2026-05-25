-- Datos de Prueba para Financial API
-- Ejecutar despues de levantar MySQL

CREATE DATABASE IF NOT EXISTS financial_api_cliente;
CREATE DATABASE IF NOT EXISTS financial_api_productos;

USE financial_api_cliente;

CREATE TABLE IF NOT EXISTS clientes (
	id BIGINT PRIMARY KEY AUTO_INCREMENT,
	codigo_unico VARCHAR(255) NOT NULL UNIQUE,
	nombres VARCHAR(100) NOT NULL,
	apellidos VARCHAR(100) NOT NULL,
	tipo_documento VARCHAR(20) NOT NULL,
	numero_documento VARCHAR(50) NOT NULL UNIQUE,
	fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	INDEX idx_codigo_unico (codigo_unico),
	INDEX idx_numero_documento (numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO clientes (codigo_unico, nombres, apellidos, tipo_documento, numero_documento)
VALUES ('CLI001', 'Juan', 'Perez', 'CC', '1234567890')
ON DUPLICATE KEY UPDATE
	nombres = VALUES(nombres),
	apellidos = VALUES(apellidos),
	tipo_documento = VALUES(tipo_documento),
	numero_documento = VALUES(numero_documento);

INSERT INTO clientes (codigo_unico, nombres, apellidos, tipo_documento, numero_documento)
VALUES ('CLI002', 'Maria', 'Gonzalez', 'CC', '9876543210')
ON DUPLICATE KEY UPDATE
	nombres = VALUES(nombres),
	apellidos = VALUES(apellidos),
	tipo_documento = VALUES(tipo_documento),
	numero_documento = VALUES(numero_documento);

INSERT INTO clientes (codigo_unico, nombres, apellidos, tipo_documento, numero_documento)
VALUES ('CLI003', 'Carlos', 'Lopez', 'TI', '1111111111')
ON DUPLICATE KEY UPDATE
	nombres = VALUES(nombres),
	apellidos = VALUES(apellidos),
	tipo_documento = VALUES(tipo_documento),
	numero_documento = VALUES(numero_documento);

USE financial_api_productos;

CREATE TABLE IF NOT EXISTS productos_financieros (
	id BIGINT PRIMARY KEY AUTO_INCREMENT,
	codigo_unico_cliente VARCHAR(255) NOT NULL,
	tipo_producto VARCHAR(50) NOT NULL,
	nombre_producto VARCHAR(100) NOT NULL,
	numero_cuenta_producto VARCHAR(50) NOT NULL UNIQUE,
	saldo DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
	fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	INDEX idx_codigo_cliente (codigo_unico_cliente),
	INDEX idx_tipo_producto (tipo_producto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO productos_financieros (codigo_unico_cliente, tipo_producto, nombre_producto, numero_cuenta_producto, saldo)
VALUES ('CLI001', 'CUENTA_AHORRO', 'Mi Ahorro Personal', '1111111111', 5000.00)
ON DUPLICATE KEY UPDATE
	tipo_producto = VALUES(tipo_producto),
	nombre_producto = VALUES(nombre_producto),
	saldo = VALUES(saldo);

INSERT INTO productos_financieros (codigo_unico_cliente, tipo_producto, nombre_producto, numero_cuenta_producto, saldo)
VALUES ('CLI001', 'TARJETA_CREDITO', 'Tarjeta Oro', '2222222222', 10000.00)
ON DUPLICATE KEY UPDATE
	tipo_producto = VALUES(tipo_producto),
	nombre_producto = VALUES(nombre_producto),
	saldo = VALUES(saldo);

INSERT INTO productos_financieros (codigo_unico_cliente, tipo_producto, nombre_producto, numero_cuenta_producto, saldo)
VALUES ('CLI001', 'CUENTA_CORRIENTE', 'Cuenta Empresarial', '3333333333', 25000.00)
ON DUPLICATE KEY UPDATE
	tipo_producto = VALUES(tipo_producto),
	nombre_producto = VALUES(nombre_producto),
	saldo = VALUES(saldo);

INSERT INTO productos_financieros (codigo_unico_cliente, tipo_producto, nombre_producto, numero_cuenta_producto, saldo)
VALUES ('CLI002', 'CUENTA_AHORRO', 'Ahorro para Vacaciones', '4444444444', 15000.00)
ON DUPLICATE KEY UPDATE
	tipo_producto = VALUES(tipo_producto),
	nombre_producto = VALUES(nombre_producto),
	saldo = VALUES(saldo);

INSERT INTO productos_financieros (codigo_unico_cliente, tipo_producto, nombre_producto, numero_cuenta_producto, saldo)
VALUES ('CLI002', 'TARJETA_CREDITO', 'Tarjeta Platino', '5555555555', 50000.00)
ON DUPLICATE KEY UPDATE
	tipo_producto = VALUES(tipo_producto),
	nombre_producto = VALUES(nombre_producto),
	saldo = VALUES(saldo);

INSERT INTO productos_financieros (codigo_unico_cliente, tipo_producto, nombre_producto, numero_cuenta_producto, saldo)
VALUES ('CLI003', 'CUENTA_AHORRO', 'Fondo Educativo', '6666666666', 8000.00)
ON DUPLICATE KEY UPDATE
	tipo_producto = VALUES(tipo_producto),
	nombre_producto = VALUES(nombre_producto),
	saldo = VALUES(saldo);

INSERT INTO productos_financieros (codigo_unico_cliente, tipo_producto, nombre_producto, numero_cuenta_producto, saldo)
VALUES ('CLI003', 'CUENTA_CORRIENTE', 'Cuenta Principal', '7777777777', 3000.00)
ON DUPLICATE KEY UPDATE
	tipo_producto = VALUES(tipo_producto),
	nombre_producto = VALUES(nombre_producto),
	saldo = VALUES(saldo);

-- Verificar que los datos se insertaron
SELECT 'Clientes' as tabla, COUNT(*) as cantidad FROM financial_api_cliente.clientes
UNION ALL
SELECT 'Productos', COUNT(*) FROM financial_api_productos.productos_financieros;
