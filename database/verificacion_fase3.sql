-- Consultas de solo lectura para confirmar que Fase 3 está preparada.
USE sistema_bancario_poo901;

SELECT DATABASE() AS base_seleccionada;

SELECT tabla, CASE WHEN existe = 1 THEN 'OK' ELSE 'FALTA' END AS estado
FROM (
    SELECT requeridas.tabla,
           EXISTS (
               SELECT 1 FROM information_schema.tables t
               WHERE t.table_schema = DATABASE() AND t.table_name = requeridas.tabla
           ) AS existe
    FROM (
        SELECT 'clientes' AS tabla UNION ALL
        SELECT 'telefonos_clientes' UNION ALL
        SELECT 'cuentas' UNION ALL
        SELECT 'transacciones' UNION ALL
        SELECT 'usuarios'
    ) requeridas
) comprobacion
ORDER BY tabla;

SELECT rol, COUNT(*) AS usuarios_activos
FROM usuarios
WHERE activo = 1
GROUP BY rol
ORDER BY rol;

SELECT nombre_usuario, rol, dui_cliente, activo
FROM usuarios
ORDER BY rol, nombre_usuario;

SELECT estado_cuenta, COUNT(*) AS cantidad
FROM cuentas
GROUP BY estado_cuenta
ORDER BY estado_cuenta;

SELECT tipo_transaccion, COUNT(*) AS cantidad, COALESCE(SUM(monto), 0) AS total
FROM transacciones
GROUP BY tipo_transaccion
ORDER BY tipo_transaccion;
