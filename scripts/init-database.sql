-- ============================================
-- Script de Inicialización de Base de Datos
-- Sistema de Pedidos Online
-- ============================================

-- Crear base de datos si no existe
CREATE DATABASE IF NOT EXISTS ecommerce CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Usar la base de datos
USE ecommerce;

-- ============================================
-- Tabla: users (user-service)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Tabla: products (inventory-service)
-- ============================================
CREATE TABLE IF NOT EXISTS product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Tabla: orders (order-service)
-- ============================================
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Tabla: order_items (order-service)
-- ============================================
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Tabla: payments (payment-service)
-- ============================================
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    payment_id VARCHAR(100),
    reason VARCHAR(255),
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    INDEX idx_order_id (order_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Datos de Prueba
-- ============================================

-- Insertar usuarios de prueba
INSERT INTO users (first_name, last_name, email, password) VALUES
('Juan', 'Pérez', 'juan.perez@example.com', 'password123'),
('María', 'González', 'maria.gonzalez@example.com', 'password123'),
('Carlos', 'Rodríguez', 'carlos.rodriguez@example.com', 'password123'),
('Ana', 'Martínez', 'ana.martinez@example.com', 'password123'),
('Luis', 'López', 'luis.lopez@example.com', 'password123')
ON DUPLICATE KEY UPDATE email=email;

-- Insertar productos de prueba
INSERT INTO product (name, stock) VALUES
('Laptop Dell XPS 13', 10),
('iPhone 15 Pro', 25),
('Samsung Galaxy S24', 30),
('AirPods Pro', 50),
('Monitor LG 27" 4K', 15),
('Teclado Mecánico Logitech', 40),
('Mouse Inalámbrico Razer', 35),
('Auriculares Sony WH-1000XM5', 20)
ON DUPLICATE KEY UPDATE name=name;

-- ============================================
-- Verificación
-- ============================================
SELECT '✅ Base de datos inicializada correctamente' AS status;
SELECT COUNT(*) AS total_users FROM users;
SELECT COUNT(*) AS total_products FROM product;


