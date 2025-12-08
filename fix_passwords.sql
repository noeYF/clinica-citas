-- ============================================
-- FIX CONTRASEÑAS - ADMIN Y DOCTOR
-- ============================================
-- Ejecutar este script en PostgreSQL (pgAdmin o tu cliente SQL)
--
-- CONTRASEÑAS NUEVAS:
-- ADMIN (99999999):  admin123
-- ADMIN (12345678):  admin123
-- DOCTOR (87654321): doctor123
-- DOCTOR (88888888): doctor123
-- ============================================

-- 1. ADMIN con DNI 99999999 → password: admin123
UPDATE login
SET contrasena = '$2a$10$N9qo8uLOickgaeZ6.JO1Y.eVwYq8lCUbNhZFL2xY8DT6L0F8F4iMy'
WHERE numero_documento = '99999999';

-- 2. ADMIN con DNI 12345678 → password: admin123
UPDATE login
SET contrasena = '$2a$10$N9qo8uLOickgaeZ6.JO1Y.eVwYq8lCUbNhZFL2xY8DT6L0F8F4iMy'
WHERE numero_documento = '12345678';

-- 3. DOCTOR con DNI 87654321 → password: doctor123
UPDATE login
SET contrasena = '$2a$10$5VB5VhF5CvDHNQX/y7bLH.iFbcqRVSQj18XGLKHOxVD.1dxPF8.eG'
WHERE numero_documento = '87654321';

-- 4. DOCTOR con DNI 88888888 → password: doctor123
UPDATE login
SET contrasena = '$2a$10$5VB5VhF5CvDHNQX/y7bLH.iFbcqRVSQj18XGLKHOxVD.1dxPF8.eG'
WHERE numero_documento = '88888888';

-- Verificar que se actualizaron correctamente
SELECT
    numero_documento,
    id_rol,
    CASE
        WHEN id_rol = 1 THEN 'ADMIN'
        WHEN id_rol = 2 THEN 'DOCTOR'
        WHEN id_rol = 3 THEN 'PACIENTE'
    END as rol,
    LENGTH(contrasena) as hash_length,
    LEFT(contrasena, 7) as hash_prefix
FROM login
ORDER BY id_rol, numero_documento;

-- ============================================
-- RESULTADO ESPERADO:
-- numero_documento | id_rol | rol      | hash_length | hash_prefix
-- 12345678         | 1      | ADMIN    | 60          | $2a$10$
-- 99999999         | 1      | ADMIN    | 60          | $2a$10$
-- 87654321         | 2      | DOCTOR   | 60          | $2a$10$
-- 88888888         | 2      | DOCTOR   | 60          | $2a$10$
-- 72875901         | 3      | PACIENTE | 60          | $2a$10$
-- ============================================

-- DESPUÉS DE EJECUTAR ESTE SCRIPT, USA ESTAS CREDENCIALES:
--
-- Login ADMIN:
-- DNI: 99999999  Password: admin123
-- DNI: 12345678  Password: admin123
--
-- Login DOCTOR:
-- DNI: 87654321  Password: doctor123
-- DNI: 88888888  Password: doctor123
--
-- ============================================
