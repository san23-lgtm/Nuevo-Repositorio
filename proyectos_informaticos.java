-- ==========================================================
-- 1. CREACIÓN DE LA BASE DE DATOS Y TABLAS PRINCIPALES   
-- ==========================================================
CREATE DATEBASE IF NO EXISTS proyectos_informaticos;
USE proyectos_informaticos;

--Tabla 1: Proyecto
CREATE TABLE proyecto (
    id_proyecto INT AUTO_INCREMENT PRIMARY KEY,
    nombre_proyecto VARCHAR(100) NOT NULL,
    codigo_fuente VARCHAR(50),
    presupuesto DECIMAL(12,2) NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla 2: Fase (Componentes del proyecto)
CREATE TABLE fase (
    id_fase
    id_proyecto
    nombre_fase
    costo_fase
    CONSTRAINT fk_proyecto_fase FOREIN KEY (id_proyecto)
        REFERENCES proyecto(id_proyecto) ON DELETE CASCADE
);

-- Tablas de respaldo (Copia para Triggers) de la tabla "proyecto"
CREATE TABLE copia_actualizados_proyecto (
    id_copia INT AUTO_INCREMENT,
    id_proyecto INT,
    nombre_proyecto VARCHAR(100),   
    codigo_fuente VARCHAR(50),
    presupuesto DECIMAL (12,2),
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE copia_eliminados_proyecto (
    id_copia INT AUTO_INCREMENT PRIMARY KEY,
    id_proyecto INT,
    nombre_proyecto VARCHAR(100),
    codigo_fuente VARCHAR(50),
    presupuesto DECIMAL(12,2),
    fecha_eliminacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- =========================================================
-- 2. PROCEDIMIENTOS ALMACENADOS (CRUD)
-- =========================================================

DELIMITER //

-- ---------- CRUD TABLA PROYECTO ----------

-- CREATE (insert proyecto)
CREATE PROCEDURE sp_crear_proyecto(
    IN p_nombre VARCHAR(100),
    IN p_codigo VARCHAR(50),
    IN p_presupuesto DECIMAL(12,2)
)
BEGIN
    INSERT INTO proyecto (nombre_proyecto, codigo_fuente, presupuesto)}
    VALUES (p_nombre, p_codigo, p_presupuesto);
END //

-- READ (consultar proyectos)
CREATE PROCEDURE sp_obtener_proyectos()
BEGIN
    SELECT * FROM proyecto;
END //

UPDATE (Actualizar Proyecto)
CREATE PROCEDURE  sop_actualizar_proyecto(
    IN p_id INT,
    IN p_nombre VARCHAR(100),
    IN p_codigo VARCHAR(50),
    IN p_presupuesto DECIMAL(12,2)
)
BEGIN
    UPDATE proyecto
    SET nombre_proyecto = p_nombre
        codigo_fuente = p_codigo    
        presupuesto = p_presupuesto
    WHERE id_proyecto = p_id;
END //

-- DELETE (Eliminar Proyecto)
CREATE PROCEDURE sp_eliminar_proyecto(
    IN p_id INT
)
BEGIN
    DELETE FROM proyecto WHERE id_proyecto = p_id;
END //


-- ---------- CRUD TABLA FASE ----------

-- CREATE (Insertar Fase)
CREATE PROCEDURE sp_crear_fase(
    IN p_id_proyecto INT,
    IN p_nombre_fase VARCHAR(100),
    IN p_costo DECIMAL(10,2)
)
BEGIN
    INSERT INTO fase (id_proyecto, nombre_fase, costo_fase) 
    VALUES (p_id_proyecto, p_nombre_fase, p_costo);
END //

-- READ (Consultar Fases)
CREATE PROCEDURE sp_obtener_fases()
BEGIN
    SELECT * FROM fase;
END //

-- UPDATE (Actualizar Fase)
CREATE PROCEDURE sp_actualizar_fase(
    IN p_id_fase INT,
    IN p_nombre_fase VARCHAR(100),
    IN p_costo DECIMAL(10,2)
)
BEGIN
    UPDATE fase 
    SET nombre_fase = p_nombre_fase, 
        costo_fase = p_costo 
    WHERE id_fase = p_id_fase;
END //

-- DELETE (Eliminar Fase)
CREATE PROCEDURE sp_eliminar_fase(
    IN p_id_fase INT
)
BEGIN
    DELETE FROM fase WHERE id_fase = p_id_fase;
END //


-- ==========================================================
-- 3. FUNCIÓN DEFINIDA POR EL USUARIO (UDF)
-- ==========================================================
-- Calcula el costo total acumulado de las fases de un proyecto (Suma matemática)
CREATE FUNCTION fn_calcular_costo_fases(p_id_proyecto INT) 
RETURNS DECIMAL(12,2)
DETERMINISTIC
BEGIN
    DECLARE total_costo DECIMAL(12,2);
    
    SELECT COALESCE(SUM(costo_fase), 0) INTO total_costo 
    FROM fase 
    WHERE id_proyecto = p_id_proyecto;
    
    RETURN total_costo;
END //


-- ==========================================================
-- 4. TRIGGERS (AUDITORÍA DE ACTUALIZACIONES Y ELIMINACIONES)
-- ==========================================================

-- Trigger para guardar registros actualizados de la tabla 'proyecto'
CREATE TRIGGER trg_after_update_proyecto
AFTER UPDATE ON proyecto
FOR EACH ROW
BEGIN
    INSERT INTO copia_actualizados_proyecto (id_proyecto, nombre_proyecto, codigo_fuente, presupuesto)
    VALUES (OLD.id_proyecto, OLD.nombre_proyecto, OLD.codigo_fuente, OLD.presupuesto);
END //

-- Trigger para guardar registros eliminados de la tabla 'proyecto'
CREATE TRIGGER trg_after_delete_proyecto
AFTER DELETE ON proyecto
FOR EACH ROW
BEGIN
    INSERT INTO copia_eliminados_proyecto (id_proyecto, nombre_proyecto, codigo_fuente, presupuesto)
    VALUES (OLD.id_proyecto, OLD.nombre_proyecto, OLD.codigo_fuente, OLD.presupuesto);
END //

DELIMITER ;