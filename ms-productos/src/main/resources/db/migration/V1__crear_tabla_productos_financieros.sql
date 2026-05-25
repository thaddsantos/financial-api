-- Migración inicial: Crear tabla PRODUCTOS FINANCIEROS
-- Esta tabla almacena los productos (cuentas, tarjetas, etc.) de cada cliente

CREATE TABLE IF NOT EXISTS productos_financieros (
    -- ID: Clave primaria auto-incrementada
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- CODIGO_UNICO_CLIENTE: Referencia al cliente (no usamos FK para desacoplamiento)
    codigo_unico_cliente VARCHAR(255) NOT NULL,
    
    -- Información del producto
    tipo_producto VARCHAR(50) NOT NULL COMMENT 'Ej: CUENTA_AHORRO, TARJETA_CREDITO, CUENTA_CORRIENTE',
    nombre_producto VARCHAR(100) NOT NULL,
    numero_cuenta_producto VARCHAR(50) NOT NULL UNIQUE,
    saldo DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    
    -- Auditoría
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Índices
    INDEX idx_codigo_cliente (codigo_unico_cliente),
    INDEX idx_tipo_producto (tipo_producto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
