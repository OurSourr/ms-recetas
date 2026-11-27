-- ============================================================
-- OUR SOUR - MICRO SERVICIO DE RECETAS Y DESCUBRIMIENTO
-- Datos iniciales de demostración
-- MySQL 8.4
--
-- Requiere que schema.sql haya sido ejecutado previamente.
-- El automatizador debe proporcionar @id_producto_tradicional
-- utilizando el identificador obtenido desde ms-catalogo.
--
-- No elimina ni sobrescribe registros existentes.
-- ============================================================

USE `our_sour_recetas`;

SET NAMES utf8mb4;

START TRANSACTION;

-- ============================================================
-- 1. CATEGORIAS
-- ============================================================

INSERT INTO categoria_ingrediente (nombre, descripcion, activo)
SELECT 'Destilados', 'Bebidas destiladas', 1
WHERE NOT EXISTS (
    SELECT 1 FROM categoria_ingrediente
    WHERE nombre = 'Destilados'
);

INSERT INTO categoria_ingrediente (nombre, descripcion, activo)
SELECT 'Frutas y cítricos', 'Frutas utilizadas en preparaciones', 1
WHERE NOT EXISTS (
    SELECT 1 FROM categoria_ingrediente
    WHERE nombre = 'Frutas y cítricos'
);

SET @id_destilados = (
    SELECT id_categoria
    FROM categoria_ingrediente
    WHERE nombre = 'Destilados'
);

SET @id_frutas = (
    SELECT id_categoria
    FROM categoria_ingrediente
    WHERE nombre = 'Frutas y cítricos'
);

-- ============================================================
-- 2. INGREDIENTES
-- ============================================================

INSERT INTO ingrediente (
    id_categoria, nombre, descripcion,
    activo, created_at, updated_at
)
SELECT
    @id_destilados,
    'Gin',
    'Destilado utilizado como base para preparar cócteles.',
    1, NOW(6), NOW(6)
WHERE NOT EXISTS (
    SELECT 1 FROM ingrediente WHERE nombre = 'Gin'
);

INSERT INTO ingrediente (
    id_categoria, nombre, descripcion,
    activo, created_at, updated_at
)
SELECT
    @id_frutas,
    'Limón',
    'Fruta cítrica utilizada en la preparación de cócteles.',
    1, NOW(6), NOW(6)
WHERE NOT EXISTS (
    SELECT 1 FROM ingrediente WHERE nombre = 'Limón'
);

SET @id_gin = (
    SELECT id_ingrediente
    FROM ingrediente
    WHERE nombre = 'Gin'
);

SET @id_limon = (
    SELECT id_ingrediente
    FROM ingrediente
    WHERE nombre = 'Limón'
);

-- ============================================================
-- 3. RECETA DE DEMOSTRACION
-- ============================================================

INSERT INTO receta (
    titulo, descripcion, publicada,
    activo, created_at, updated_at
)
SELECT
    'Gin Sour',
    'Cóctel preparado con gin, limón y base Our Sour.',
    0, 1, NOW(6), NOW(6)
WHERE @id_producto_tradicional > 0
AND NOT EXISTS (
    SELECT 1 FROM receta WHERE titulo = 'Gin Sour'
);

-- Identificar exclusivamente la receta recién creada.
SET @id_receta_nueva = IF(
    ROW_COUNT() = 1,
    LAST_INSERT_ID(),
    NULL
);

-- ============================================================
-- 4. INGREDIENTES DE LA RECETA
-- ============================================================

INSERT INTO receta_ingrediente (
    id_receta, id_ingrediente, cantidad,
    unidad, obligatorio, orden
)
SELECT @id_receta_nueva, @id_gin, 60, 'ml', 1, 1
WHERE @id_receta_nueva IS NOT NULL;

INSERT INTO receta_ingrediente (
    id_receta, id_ingrediente, cantidad,
    unidad, obligatorio, orden
)
SELECT @id_receta_nueva, @id_limon, 30, 'ml', 1, 2
WHERE @id_receta_nueva IS NOT NULL;

-- ============================================================
-- 5. PASOS DE PREPARACION
-- ============================================================

INSERT INTO paso_receta (
    id_receta, numero_paso, instruccion
)
SELECT
    @id_receta_nueva,
    1,
    'Agregar el gin, el limón y la base Our Sour a una coctelera.'
WHERE @id_receta_nueva IS NOT NULL;

INSERT INTO paso_receta (
    id_receta, numero_paso, instruccion
)
SELECT
    @id_receta_nueva,
    2,
    'Agregar hielo y agitar enérgicamente.'
WHERE @id_receta_nueva IS NOT NULL;

INSERT INTO paso_receta (
    id_receta, numero_paso, instruccion
)
SELECT
    @id_receta_nueva,
    3,
    'Servir en una copa fría.'
WHERE @id_receta_nueva IS NOT NULL;

-- ============================================================
-- 6. ASOCIACION CON PRODUCTO DE CATALOGO
-- ============================================================

INSERT INTO receta_producto (
    id_receta, id_producto_externo, principal
)
SELECT
    @id_receta_nueva,
    @id_producto_tradicional,
    1
WHERE @id_receta_nueva IS NOT NULL;

-- ============================================================
-- 7. PUBLICACION DE LA RECETA
-- ============================================================

UPDATE receta
SET publicada = 1,
    updated_at = NOW(6)
WHERE id_receta = @id_receta_nueva;

COMMIT;

-- ============================================================
-- FIN DE LOS DATOS INICIALES
-- ============================================================