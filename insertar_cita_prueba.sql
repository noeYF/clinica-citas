-- ══════════════════════════════════════════════════════════════════════
-- 📋 SCRIPT: Insertar Cita de Prueba para el Panel del Doctor
-- ══════════════════════════════════════════════════════════════════════
-- Descripción: Inserta una cita para HOY para el doctor 87654321
-- Uso: Ejecutar este script en pgAdmin o consola psql
-- ══════════════════════════════════════════════════════════════════════

-- 1. Verificar fecha de HOY
SELECT CURRENT_DATE AS fecha_hoy;

-- 2. Verificar si ya existe cita para HOY
SELECT id_cita, numero_documento_doctor, numero_documento_paciente, fecha, hora, estado
FROM cita
WHERE numero_documento_doctor = '87654321'
  AND fecha = CURRENT_DATE;

-- 3. Insertar cita de prueba para HOY
-- (Solo se inserta si no existe una cita a esa hora exacta)
INSERT INTO cita (numero_documento_paciente, numero_documento_doctor, fecha, hora, estado)
VALUES
    ('72875901', '87654321', CURRENT_DATE, '10:00:00', 'PENDIENTE')
ON CONFLICT DO NOTHING;

-- 4. Verificar que se insertó correctamente
SELECT
    c.id_cita,
    c.numero_documento_doctor,
    c.numero_documento_paciente,
    p.nombre || ' ' || p.apellido AS nombre_paciente,
    c.fecha,
    c.hora,
    c.estado
FROM cita c
LEFT JOIN paciente pac ON c.numero_documento_paciente = pac.numero_documento
LEFT JOIN persona p ON pac.numero_documento = p.numero_documento
WHERE c.numero_documento_doctor = '87654321'
  AND c.fecha = CURRENT_DATE
ORDER BY c.hora ASC;

-- 5. OPCIONAL: Insertar múltiples citas de prueba
-- Descomenta las líneas siguientes si necesitas más citas

/*
INSERT INTO cita (numero_documento_paciente, numero_documento_doctor, fecha, hora, estado)
VALUES
    ('72875901', '87654321', CURRENT_DATE, '09:00:00', 'PENDIENTE'),
    ('88888888', '87654321', CURRENT_DATE, '10:30:00', 'PENDIENTE'),
    ('72875901', '87654321', CURRENT_DATE, '14:00:00', 'ATENDIDA'),
    ('88888888', '87654321', CURRENT_DATE, '16:00:00', 'CANCELADA')
ON CONFLICT DO NOTHING;
*/

-- 6. Ver resumen de citas del doctor por fecha
SELECT
    fecha,
    COUNT(*) AS total_citas,
    SUM(CASE WHEN estado = 'PENDIENTE' THEN 1 ELSE 0 END) AS pendientes,
    SUM(CASE WHEN estado = 'ATENDIDA' THEN 1 ELSE 0 END) AS atendidas,
    SUM(CASE WHEN estado = 'CANCELADA' THEN 1 ELSE 0 END) AS canceladas
FROM cita
WHERE numero_documento_doctor = '87654321'
GROUP BY fecha
ORDER BY fecha DESC
LIMIT 10;

-- 7. TROUBLESHOOTING: Verificar DNI con espacios
-- Esto te ayuda a detectar si hay espacios en blanco en los DNI
SELECT
    id_cita,
    '|' || numero_documento_doctor || '|' AS dni_doctor_con_pipes,
    LENGTH(numero_documento_doctor) AS longitud_dni,
    fecha,
    hora,
    estado
FROM cita
WHERE numero_documento_doctor LIKE '%87654%'
ORDER BY fecha DESC
LIMIT 5;

-- 8. TROUBLESHOOTING: Limpiar espacios en DNI (si es necesario)
-- SOLO ejecuta esto si el paso 7 muestra que hay espacios

/*
-- ADVERTENCIA: Esto modificará los datos en la base de datos
UPDATE cita SET numero_documento_doctor = TRIM(numero_documento_doctor);
UPDATE cita SET numero_documento_paciente = TRIM(numero_documento_paciente);
UPDATE doctor SET numero_documento = TRIM(numero_documento);
UPDATE paciente SET numero_documento = TRIM(numero_documento);
UPDATE persona SET numero_documento = TRIM(numero_documento);
UPDATE login SET numero_documento = TRIM(numero_documento);
*/

-- ══════════════════════════════════════════════════════════════════════
-- 📝 NOTAS:
-- ══════════════════════════════════════════════════════════════════════
--
-- - Este script inserta una cita para el paciente '72875901'
-- - Si ese paciente no existe, la inserción FALLARÁ por foreign key
-- - Verifica primero que el paciente exista:
--     SELECT * FROM paciente WHERE numero_documento = '72875901';
--
-- - La hora se inserta como '10:00:00' (10 AM)
-- - Puedes cambiar la hora según necesites
--
-- - El estado por defecto es 'PENDIENTE'
-- - Valores válidos: PENDIENTE, ATENDIDA, CANCELADA
--
-- ══════════════════════════════════════════════════════════════════════
