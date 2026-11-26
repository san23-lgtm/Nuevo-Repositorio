SELECT 
    p.codigo_pedido,
    p.codigo_cliente,
    dp.codigo_producto,
    dp.cantidad,
    dp.precio_unidad,
    (dp.cantidad * dp.precio_unidad) AS total_linea,
    p.fecha_pedido
FROM db_staging_jardineria.stg_pedido p
JOIN db_staging_jardineria.stg_detalle_pedido dp 
    ON p.codigo_pedido = dp.codigo_pedido;

USE db_datamart_jardineria;

--Limpiar la tabla de hechos para una carga Limpia
TRUNCATE TABLE fact_ventas;

--Insertar datos transformados desde Staging para el Data Mart
INSERT INTO fact_ventas_ventas (codigo_pedido, id_cliente, id _ producto, cantidad, precio unitario, total_venta, fecha_pedido)
SELECT
    sp.codigo_pedido
    sp.codigo_cliente
    sdp.cantidad
    sdp.precio_unidad
    (sdp.cantidad * sdp.precio_unidad),
    sp.fecha_pedido
FROM db_staging_jardineria.stg_pedido sp
JOIN db_staging_jardineria.stg_detalle_pedido = sdp.codigo_pedido
JOIN db_staging_jardineria.stg_cliente sc ON sp.codigo_cliente = sc.codigo_cliente
JOIN db_staging_jardineria.stg_producto spro ON sdp.codigo_producto = spro.codigo_producto;