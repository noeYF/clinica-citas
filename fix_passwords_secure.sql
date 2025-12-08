-- ============================================
-- FIX CONTRASEÑAS - ADMIN Y DOCTOR (VERSIÓN SEGURA)
-- ============================================
-- Ejecutar este script en PostgreSQL (pgAdmin o tu cliente SQL)
--
-- CONTRASEÑAS NUEVAS (MÁS SEGURAS):
-- ADMIN (99999999):  Admin2025!
-- ADMIN (12345678):  Admin2025!
-- DOCTOR (87654321): Doctor2025!
-- DOCTOR (88888888): Doctor2025!
-- ============================================

-- 1. ADMIN con DNI 99999999 → password: Admin2025!
UPDATE login
SET contrasena = '$2a$10$bfJScg5ereXY3JuXtGXRJ.uvrpRb98RXEvKx1yNHFAznZvpY7e5ki'
WHERE numero_documento = '99999999';

-- 2. ADMIN con DNI 12345678 → password: Admin2025!
UPDATE login
SET contrasena = '$2a$10$bfJScg5ereXY3JuXtGXRJ.uvrpRb98RXEvKx1yNHFAznZvpY7e5ki'
WHERE numero_documento = '12345678';

-- 3. DOCTOR con DNI 87654321 → password: Doctor2025!
UPDATE login
SET contrasena = '$2a$10$deVjJRxcMx0sEfZEcDvTeO9uE5BYv5pjAh.yR4El952yYYajQ3umi'
WHERE numero_documento = '87654321';

-- 4. DOCTOR con DNI 88888888 → password: Doctor2025!
UPDATE login
SET contrasena = '$2a$10$deVjJRxcMx0sEfZEcDvTeO9uE5BYv5pjAh.yR4El952yYYajQ3umi'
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
-- DESPUÉS DE EJECUTAR ESTE SCRIPT, USA ESTAS CREDENCIALES:
--
-- Login ADMIN:
-- DNI: 99999999  Password: Admin2025!
-- DNI: 12345678  Password: Admin2025!
--
-- Login DOCTOR:
-- DNI: 87654321  Password: Doctor2025!
-- DNI: 88888888  Password: Doctor2025!
--
-- ============================================
-- NOTA: Estos son los mismos hashes que generó /debug-auth
-- ============================================
