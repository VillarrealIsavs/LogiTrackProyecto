
USE logitrack;

-- ============================================================
-- 1. OBTENER EL ADMINISTRADOR EXISTENTE
-- ============================================================

SET @admin_id = (
    SELECT id
    FROM persona
    WHERE documento = '1010101010'
    LIMIT 1
);

-- ============================================================
-- 2. PRODUCTOS
-- ============================================================

INSERT INTO producto
(nombre, descripcion, categoria, precio, marca, talla, color)
VALUES
    ('Camiseta básica', 'Camiseta de algodón', 'CAMISETAS', 45000, 'Urban Style', 'M', 'Negro'),
    ('Pantalón jean', 'Jean clásico', 'PANTALONES', 95000, 'Denim Co', 'L', 'Azul'),
    ('Chaqueta deportiva', 'Chaqueta ligera', 'CHAQUETAS', 120000, 'Sport Wear', 'M', 'Gris'),
    ('Vestido casual', 'Vestido para uso diario', 'VESTIDOS', 85000, 'Fashion Co', 'S', 'Rosa'),
    ('Gorra deportiva', 'Gorra ajustable', 'GORRAS', 35000, 'Sport Wear', 'Única', 'Blanco');

SET @producto1 = LAST_INSERT_ID();

-- ============================================================
-- 3. BODEGAS
-- ============================================================

INSERT INTO bodega
(nombre, ubicacion, ciudad, capacidad, encargado_id)
VALUES
    ('Bodega Central', 'Zona Industrial, Calle 45', 'Bucaramanga', 5000, @admin_id),
    ('Bodega Norte', 'Avenida Los Comuneros', 'Floridablanca', 3000, @admin_id),
    ('Bodega Sur', 'Sector Cañaveral', 'Floridablanca', 2500, @admin_id);

SET @bodega1 = LAST_INSERT_ID();

-- ============================================================
-- 4. CLIENTES
-- ============================================================

INSERT INTO cliente
(nombre, apellido, documento, telefono, correo)
VALUES
    ('Laura', 'Martínez', '1098765432', '3001234567', 'laura@email.com'),
    ('Daniel', 'Rodríguez', '1098765433', '3019876543', 'daniel@email.com'),
    ('Sofía', 'Gómez', '1098765434', '3024567890', 'sofia@email.com');

-- ============================================================
-- 5. INVENTARIO INICIAL
-- ============================================================

INSERT INTO inventario_bodega
(bodega_id, producto_id, cantidad)
VALUES
    (@bodega1, @producto1, 50),
    (@bodega1, @producto1 + 1, 30),
    (@bodega1, @producto1 + 2, 20),
    (@bodega1, @producto1 + 3, 15),
    (@bodega1, @producto1 + 4, 25),
    (@bodega1 + 1, @producto1, 15),
    (@bodega1 + 1, @producto1 + 1, 8),
    (@bodega1 + 1, @producto1 + 2, 12),
    (@bodega1 + 2, @producto1 + 3, 10),
    (@bodega1 + 2, @producto1 + 4, 5);

-- ============================================================
-- 6. MOVIMIENTOS DE INVENTARIO
-- ============================================================

INSERT INTO movimiento
(fecha, tipo, persona_id, bodega_origen_id, bodega_destino_id)
VALUES
    (NOW(), 'ENTRADA', @admin_id, NULL, @bodega1),
    (NOW(), 'TRANSFERENCIA', @admin_id, @bodega1, @bodega1 + 1),
    (NOW(), 'SALIDA', @admin_id, @bodega1 + 1, NULL);

SET @movimiento1 = LAST_INSERT_ID();

-- ============================================================
-- 7. DETALLES DE MOVIMIENTOS
-- ============================================================

INSERT INTO detalle_movimiento
(movimiento_id, producto_id, cantidad)
VALUES
    (@movimiento1, @producto1, 50),
    (@movimiento1, @producto1 + 1, 30),
    (@movimiento1 + 1, @producto1, 5),
    (@movimiento1 + 1, @producto1 + 2, 3),
    (@movimiento1 + 2, @producto1 + 1, 4);

-- ============================================================
-- 8. AUDITORÍA
-- ============================================================

INSERT INTO auditoria
(tipo_operacion, fecha_hora, persona_id, entidad, entidad_id,
 valores_anteriores, valores_nuevos)
VALUES
    ('INSERT', NOW(), @admin_id, 'Producto', @producto1,
     NULL,
     '{"nombre":"Camiseta básica","precio":45000,"categoria":"CAMISETAS"}'),

    ('INSERT', NOW(), @admin_id, 'Bodega', @bodega1,
     NULL,
     '{"nombre":"Bodega Central","ciudad":"Bucaramanga"}'),

    ('INSERT', NOW(), @admin_id, 'Movimiento', @movimiento1,
     NULL,
     '{"tipo":"ENTRADA","bodegaDestino":"Bodega Central"}');

-- ============================================================
-- 9. VERIFICACIÓN GENERAL
-- ============================================================

SELECT 'Productos' AS tabla, COUNT(*) AS registros FROM producto
UNION ALL
SELECT 'Bodegas', COUNT(*) FROM bodega
UNION ALL
SELECT 'Clientes', COUNT(*) FROM cliente
UNION ALL
SELECT 'Inventarios', COUNT(*) FROM inventario_bodega
UNION ALL
SELECT 'Movimientos', COUNT(*) FROM movimiento
UNION ALL
SELECT 'Detalles', COUNT(*) FROM detalle_movimiento
UNION ALL
SELECT 'Auditorias', COUNT(*) FROM auditoria;

-- ============================================================
-- 10. CONSULTA DE INVENTARIO POR BODEGA
-- ============================================================

SELECT
    b.nombre AS bodega,
    p.nombre AS producto,
    p.categoria,
    i.cantidad AS existencias
FROM inventario_bodega i
         INNER JOIN bodega b ON i.bodega_id = b.id
         INNER JOIN producto p ON i.producto_id = p.id
ORDER BY b.id, p.id;
