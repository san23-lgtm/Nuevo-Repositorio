USE db_datamart_jardineria;

-- ==============================================================================
-- PASO 1: CARGA DE DIMENSIONES (Extract, Transform & Load)
-- ==============================================================================

-- 1.1 Cargar Dimensión Cliente (Upsert: inserta nuevos o actualiza existentes)
INSERT INTO dim_cliente (codigo_cliente, nombre_cliente, ciudad, pais)
SELECT DISTINCT 
    codigo_cliente,
    TRIM(nombre_cliente),
    TRIM(ciudad),
    TRIM(pais)
FROM db_staging_jardineria.stg_cliente
ON DUPLICATE KEY UPDATE 
    nombre_cliente = VALUES(nombre_cliente),
    ciudad = VALUES(ciudad),
    pais = VALUES(pais);

-- 1.2 Cargar Dimensión Producto
INSERT INTO dim_producto (codigo_producto, nombre, gama, proveedor)
SELECT DISTINCT 
    codigo_producto,
    TRIM(nombre),
    TRIM(gama),
    TRIM(proveedor)
FROM db_staging_jardineria.stg_producto
ON DUPLICATE KEY UPDATE 
    nombre = VALUES(nombre),
    gama = VALUES(gama),
    proveedor = VALUES(proveedor);

-- 1.3 Cargar Dimensión Tiempo a partir de las fechas únicas de pedidos
INSERT IGNORE INTO dim_tiempo (id_tiempo, fecha, anio, trimestre, mes, nombre_mes, dia, dia_semana)
SELECT DISTINCT
    CAST(DATE_FORMAT(fecha_pedido, '%Y%m%d') AS UNSIGNED) AS id_tiempo,
    fecha_pedido AS fecha,
    YEAR(fecha_pedido) AS anio,
    QUARTER(fecha_pedido) AS trimestre,
    MONTH(fecha_pedido) AS mes,
    MONTHNAME(fecha_pedido) AS nombre_mes,
    DAY(fecha_pedido) AS dia,
    DAYNAME(fecha_pedido) AS dia_semana
FROM db_staging_jardineria.stg_pedido
WHERE fecha_pedido IS NOT NULL;


-- ==============================================================================
-- PASO 2: CARGA DE LA TABLA DE HECHOS (Fact Ventas)
-- ==============================================================================

-- Limpiar la tabla de hechos para una recarga completa (Full Load)
TRUNCATE TABLE fact_ventas;

-- Insertar hechos cruzando Staging con las Dimensiones ya cargadas
INSERT INTO fact_ventas (
    codigo_pedido, 
    id_cliente, 
    id_producto, 
    id_tiempo, 
    cantidad, 
    precio_unitario, 
    total_venta
)
SELECT 
    sp.codigo_pedido,
    dc.id_cliente,       -- Clave subrogada obtenida de dim_cliente
    dp.id_producto,      -- Clave subrogada obtenida de dim_producto
    dt.id_tiempo,        -- Clave subrogada obtenida de dim_tiempo
    sdp.cantidad,
    sdp.precio_unidad,
    (sdp.cantidad * sdp.precio_unidad) AS total_venta
FROM db_staging_jardineria.stg_pedido sp
INNER JOIN db_staging_jardineria.stg_detalle_pedido sdp 
    ON sp.codigo_pedido = sdp.codigo_pedido
-- Lookup hacia las dimensiones del Data Mart usando las claves naturales
INNER JOIN db_datamart_jardineria.dim_cliente dc 
    ON sp.codigo_cliente = dc.codigo_cliente
INNER JOIN db_datamart_jardineria.dim_producto dp 
    ON sdp.codigo_producto = dp.codigo_producto
INNER JOIN db_datamart_jardineria.dim_tiempo dt 
    ON sp.fecha_pedido = dt.fecha;