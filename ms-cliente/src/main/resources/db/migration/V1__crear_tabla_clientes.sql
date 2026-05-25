-- Migración inicial: Crear tabla CLIENTES
-- Esta tabla almacena la información de los clientes
-- Flyway ejecutará esto automáticamente en el primer inicio

CREATE TABLE IF NOT EXISTS clientes (
    -- ID: Clave primaria auto-incrementada
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- CODIGO_UNICO: Identificador único del cliente (será encriptado en el BFF)
    codigo_unico VARCHAR(255) NOT NULL UNIQUE,
    
    -- Datos personales
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    tipo_documento VARCHAR(20) NOT NULL COMMENT 'Ej: CC (Cédula), TI (Tarjeta Identidad), etc',
    numero_documento VARCHAR(50) NOT NULL UNIQUE,
    
    -- Auditoría
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Índices para búsquedas rápidas
    INDEX idx_codigo_unico (codigo_unico),
    INDEX idx_numero_documento (numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
