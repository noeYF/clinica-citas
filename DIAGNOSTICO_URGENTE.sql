-- ═══════════════════════════════════════════════════════════════════
-- 🔍 DIAGNÓSTICO URGENTE: Por qué no encuentra las citas
-- ═══════════════════════════════════════════════════════════════════

-- PASO 1: Ver el DNI EXACTO en la tabla cita con pipes para detectar espacios
SELECT
    id_cita,
    '|' || numero_documento_doctor || '|' AS dni_doctor_con_pipes,
    LENGTH(numero_documento_doctor) AS longitud_dni_doctor,
    '|' || numero_documento_paciente || '|' AS dni_paciente_con_pipes,
    fecha,
    hora,
    estado
FROM cita
WHERE id_cita = 3;  -- La cita que dijiste que existe

-- PASO 2: Ver si hay alguna cita con DNI que contenga '88888888'
SELECT
    id_cita,
    numero_documento_doctor,
    LENGTH(numero_documento_doctor) AS longitud,
    fecha,
    hora
FROM cita
WHERE numero_documento_doctor LIKE '%88888888%';

-- PASO 3: Ver TODAS las citas que existen (sin filtros)
SELECT
    id_cita,
    numero_documento_doctor,
    numero_documento_paciente,
    fecha,
    hora,
    estado
FROM cita
ORDER BY fecha DESC
LIMIT 10;

-- PASO 4: Comparación byte a byte del DNI
SELECT
    id_cita,
    numero_documento_doctor,
    LENGTH(numero_documento_doctor) AS longitud_real,
    LENGTH(TRIM(numero_documento_doctor)) AS longitud_sin_espacios,
    numero_documento_doctor = '88888888' AS coincide_exacta,
    TRIM(numero_documento_doctor) = '88888888' AS coincide_con_trim,
    encode(numero_documento_doctor::bytea, 'hex') AS bytes_hex
FROM cita
WHERE id_cita = 3;

-- PASO 5: Ver el doctor en la tabla doctor
SELECT
    numero_documento,
    '|' || numero_documento || '|' AS dni_con_pipes,
    LENGTH(numero_documento) AS longitud
FROM doctor
WHERE numero_documento LIKE '%88888888%';

-- ═══════════════════════════════════════════════════════════════════
-- 📋 EJECUTA ESTAS QUERIES Y COPIA LOS RESULTADOS COMPLETOS
-- ═══════════════════════════════════════════════════════════════════
