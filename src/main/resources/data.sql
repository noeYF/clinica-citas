-- DATOS INICIALES PARA EL SISTEMA DE CLÍNICA
-- Ejecutado automáticamente al iniciar la aplicación
-- Compatible con PostgreSQL

-- ============================================
-- INSERTAR ROLES DEL SISTEMA
-- ============================================
INSERT INTO rol (nombre_rol)
VALUES ('ROLE_ADMIN')
ON CONFLICT (nombre_rol) DO NOTHING;

INSERT INTO rol (nombre_rol)
VALUES ('ROLE_DOCTOR')
ON CONFLICT (nombre_rol) DO NOTHING;

INSERT INTO rol (nombre_rol)
VALUES ('ROLE_PACIENTE')
ON CONFLICT (nombre_rol) DO NOTHING;

-- ============================================
-- INSERTAR ESPECIALIDADES MÉDICAS
-- ============================================
INSERT INTO especialidad (nombre_especialidad)
VALUES ('Medicina General')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Pediatría')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Medicina Interna')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Ginecología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Obstetricia')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Otorrinolaringología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Oftalmología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Odontología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Psicología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Psiquiatría')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Neurología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Medicina Física y Rehabilitación')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Nutrición')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Cardiología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Cirugía Cardiovascular')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Neumología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Gastroenterología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Reumatología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Traumatología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Cirugía General')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Urología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

INSERT INTO especialidad (nombre_especialidad)
VALUES ('Dermatología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

-- ============================================
-- INSERTAR USUARIO ADMINISTRADOR POR DEFECTO
-- Credenciales: DNI: 12345678 / Password: admin123
-- ============================================
-- Persona Administrador
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES ('12345678', 'DNI', 'Admin', 'Sistema', '987654321', 'Av. Principal 123', 'admin@clinica.com')
ON CONFLICT (numero_documento) DO NOTHING;

-- Login Administrador (contraseña: admin123 hasheada con BCrypt)
-- Hash BCrypt de "admin123": $2a$10$xN4J.Z9R1kQ3v0r4FpXqE.Y8yHs8iLNVH3Z.QxQZGJ5K3aQX2wKTm
INSERT INTO login (numero_documento, contrasena, id_rol)
VALUES ('12345678', '$2a$10$xN4J.Z9R1kQ3v0r4FpXqE.Y8yHs8iLNVH3Z.QxQZGJ5K3aQX2wKTm', 1)
ON CONFLICT (numero_documento) DO NOTHING;

-- Registro como Administrador
INSERT INTO administrador (numero_documento, fecha_contratacion, nivel_acceso)
VALUES ('12345678', CURRENT_DATE, 'TOTAL')
ON CONFLICT (numero_documento) DO NOTHING;

-- ============================================
-- INSERTAR DOCTOR DE PRUEBA
-- Credenciales: DNI: 87654321 / Password: doctor123
-- ============================================
-- Persona Doctor
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES ('87654321', 'DNI', 'Juan Carlos', 'Pérez López', '987123456', 'Av. Médica 456', 'doctor@clinica.com')
ON CONFLICT (numero_documento) DO NOTHING;

-- Login Doctor (contraseña: doctor123 hasheada con BCrypt)
-- Hash BCrypt de "doctor123": $2a$10$N9qo8uLOickgx2ZMRZoMs.eVa3wJdOq5qH8Y.4lWZfxEh2xQ7BNUW
INSERT INTO login (numero_documento, contrasena, id_rol)
VALUES ('87654321', '$2a$10$N9qo8uLOickgx2ZMRZoMs.eVa3wJdOq5qH8Y.4lWZfxEh2xQ7BNUW', 2)
ON CONFLICT (numero_documento) DO NOTHING;

-- Registro como Doctor
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES ('87654321', 1, '123456', CURRENT_DATE)
ON CONFLICT (numero_documento) DO NOTHING;

-- ============================================
-- AGREGAR COLUMNAS PARA INTEGRACIÓN DE PAGOS
-- ============================================
-- Agregar columnas para Stripe y MercadoPago si no existen

-- Columna transaction_id
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_name = 'pago' AND column_name = 'transaction_id') THEN
        ALTER TABLE pago ADD COLUMN transaction_id VARCHAR(255);
    END IF;
END $$;

-- Columna external_reference
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_name = 'pago' AND column_name = 'external_reference') THEN
        ALTER TABLE pago ADD COLUMN external_reference VARCHAR(255);
    END IF;
END $$;

-- Columna fecha_limite
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_name = 'pago' AND column_name = 'fecha_limite') THEN
        ALTER TABLE pago ADD COLUMN fecha_limite DATE;
    END IF;
END $$;

-- Columna ticket_url
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_name = 'pago' AND column_name = 'ticket_url') THEN
        ALTER TABLE pago ADD COLUMN ticket_url VARCHAR(500);
    END IF;
END $$;
