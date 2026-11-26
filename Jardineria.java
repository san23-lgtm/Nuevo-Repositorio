-- Crear la base de datos Staging
CREATE DATABASE IF NOT EXISTS db_staging_jardineria;
USE db_staging_jardineria;

--1. Tabla Statging: Clientes
CREATE TABLE stg_cliente (
    codigo_cliente INT PRIMARY KEY,
    nombre_cliente VARCHAR(50) NOT NULL,
    nombre_contacto VARCHAR(30),
    apellido_contacto VARCHAR(30),
    telefono VARCHAR(15),
    ciudad VARCHAR(50),
    pais VARCHAR(50),
    limite_credito DECIMAL(15,2),
    fecha_carga TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

--2. Tabla Staging: Productos
CREATE TABLE stg_producto (
    codigo_producto VARCHAR(15) PRIMARY KEY,
    nombre VARCHAR(70) NOT NULL,
    gama VARCHAR(50) NOT NULL,
    dimensiones VARCHAR(25),
    proveedor VARCHAR(50),
    precio_venta(15,2)NOT NULL,
    precio_proveedor(15,2),
    fecha_carga TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

--3. Tabla Staging: Pedidos
CREATE TABLE stg_pedido(
    codigo_pedido INT PRIMARY KEY,
    fecha_pedido DATE NOT NULL,
    fecha_esperada DATE NOT NULL,
    fecha_entrega DATE,
    estado VARCHAR(15) NOT NULL,
    codigo_cliente INT NOT NULL,
    fecha_carga TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

--4.Tabla Staging: Detalles de Pedidos
CREATE TABLE stg_detalle_pedido(
    codigo_pedido INT,
    codigo_producto VARCHAR(15),
    cantidad INT NOT NULL,
    precio_unidad DECIMAL(15,2) NOT NULL,
    numero_linea SMALLINT NOT NULL,
    PRIMARY KEY (codigo_pedido, codigo_producto),
    fecha_carga TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

--5. Tabla Staging: Pagos
CREATE TABLE stg_pago(
    codigo_cliente INT,
    forma_pago VARCHAR(40) NOT NULL,
    id_transaccion VARCHAR(50) PRIMARY KEY,
    fecha_pago DATE NOT NULLM,
    total DECIMAL(15,2) NOT NULL,
    fecha_carga TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

USE db_staging_jardineria;

-- Carga de Clientes
TRUNCATE TABLE stg_cliente;
INSERT INTO stg_cliente (codigo_cliente, nombre_cliente, nombre_contacto, apellido_contacto, telefono, ciudad, pais, limite_credito)
SELECT codigo_cliente, nombre_cliente, nombre_contacto, apellido_contacto, telefono, ciudad, pais, limite_credito
FROM jardineria.cliente;

-- Carga de Productos
TRUNCATE TABLE stg_producto;
INSERT INTO stg_producto (codigo_producto, nombre, gama, dimensiones, proveedor, precio_venta, precio_proveedor)
SELECT codigo_producto, nombre, gama, dimensiones, proveedor, precio_venta, precio_proveedor
FROM jardineria.producto;

-- Carga de Pedidos
TRUNCATE TABLE stg_pedido;
INSERT INTO stg_pedido (codigo_pedido, fecha_pedido, fecha_esperada, fecha_entrega, estado, codigo_cliente)
SELECT codigo_pedido, fecha_pedido, fecha_esperada, fecha_entrega, estado, codigo_cliente
FROM jardineria.pedido;

-- Carga de Detalles de Pedidos
TRUNCATE TABLE stg_detalle_pedido;
INSERT INTO stg_detalle_pedido (codigo_pedido, codigo_producto, cantidad, precio_unidad, numero_linea)
SELECT codigo_pedido, codigo_producto, cantidad, precio_unidad, numero_linea
FROM jardineria.detalle_pedido;

-- Carga de Pagos
TRUNCATE TABLE stg_pago;
INSERT INTO stg_pago (codigo_cliente, forma_pago, id_transaccion, fecha_pago, total)
SELECT codigo_cliente, forma_pago, id_transaccion, fecha_pago, total
FROM jardineria.pago;

SELECT 'Cliente' AS Tabla, 
       (SELECT COUNT(*) FROM jardineria.cliente) AS Registros_Origen, 
       (SELECT COUNT(*) FROM db_staging_jardineria.stg_cliente) AS Registros_Staging
UNION ALL
SELECT 'Producto', 
       (SELECT COUNT(*) FROM jardineria.producto), 
       (SELECT COUNT(*) FROM db_staging_jardineria.stg_producto)
UNION ALL
SELECT 'Pedido', 
       (SELECT COUNT(*) FROM jardineria.pedido), 
       (SELECT COUNT(*) FROM db_staging_jardineria.stg_pedido)
UNION ALL
SELECT 'Detalle Pedido', 
       (SELECT COUNT(*) FROM jardineria.detalle_pedido), 
       (SELECT COUNT(*) FROM db_staging_jardineria.stg_detalle_pedido)
UNION ALL
SELECT 'Pago', 
       (SELECT COUNT(*) FROM jardineria.pago), 
       (SELECT COUNT(*) FROM db_staging_jardineria.stg_pago);

# 1. Backup de la Base de Datos Origen (Jardinería)
mysqldump -u tu_usuario -p jardineria > bk_jardineria.sql

# 2. Backup de la Base de Datos Staging
mysqldump -u tu_usuario -p db_staging_jardineria > bk_staging_jardineria.sql