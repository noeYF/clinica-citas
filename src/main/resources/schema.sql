-- SCRIPT SQL OPTIMIZADO PARA CLÍNICA DE CITAS
-- Sistema de gestión médica con roles, citas, pagos e historia médica
-- Compatible con PostgreSQL y JPA/Hibernate

-- ============================================
-- TABLA: persona (Base de datos de personas)
-- ============================================
CREATE TABLE IF NOT EXISTS persona (
    numero_documento      VARCHAR(12) PRIMARY KEY,
    tipo_documento        VARCHAR(3) NOT NULL CHECK (tipo_documento IN ('DNI','EXT')),
    nombre                VARCHAR(25) NOT NULL,
    apellido              VARCHAR(25) NOT NULL,
    celular               VARCHAR(9),
    direccion             VARCHAR(70),
    correo                VARCHAR(50)
);

-- ============================================
-- TABLA: rol (Roles del sistema)
-- ============================================
CREATE TABLE IF NOT EXISTS rol (
    id_rol                SERIAL PRIMARY KEY,
    nombre_rol            VARCHAR(20) NOT NULL UNIQUE
);

-- ============================================
-- TABLA: login (Autenticación y autorización)
-- ============================================
CREATE TABLE IF NOT EXISTS login (
    numero_documento      VARCHAR(12) PRIMARY KEY,
    contrasena            VARCHAR(60) NOT NULL,
    id_rol                INT NOT NULL,
    CONSTRAINT fk_login_persona FOREIGN KEY (numero_documento)
        REFERENCES persona(numero_documento) ON DELETE CASCADE,
    CONSTRAINT fk_login_rol FOREIGN KEY (id_rol)
        REFERENCES rol(id_rol)
);

-- ============================================
-- TABLA: paciente (Información de pacientes)
-- ============================================
CREATE TABLE IF NOT EXISTS paciente (
    numero_documento      VARCHAR(12) PRIMARY KEY,
    estado                VARCHAR(25) NOT NULL CHECK (estado IN ('NUEVO','VIEJO','PENDIENTE_VERIFICACION')),
    fecha_nacimiento      DATE,
    sexo                  VARCHAR(1) CHECK (sexo IN ('M','F')),
    grupo_sanguineo       VARCHAR(3),
    CONSTRAINT fk_paciente_persona FOREIGN KEY (numero_documento)
        REFERENCES persona(numero_documento) ON DELETE CASCADE
);

-- ============================================
-- TABLA: especialidad (Especialidades médicas)
-- ============================================
CREATE TABLE IF NOT EXISTS especialidad (
    id_especialidad       SERIAL PRIMARY KEY,
    nombre_especialidad   VARCHAR(50) NOT NULL UNIQUE
);

-- ============================================
-- TABLA: doctor (Información de doctores)
-- ============================================
CREATE TABLE IF NOT EXISTS doctor (
    numero_documento      VARCHAR(12) PRIMARY KEY,
    id_especialidad       INT NOT NULL,
    num_colegiatura       VARCHAR(9) UNIQUE,
    fecha_contratacion    DATE,
    CONSTRAINT fk_doctor_persona FOREIGN KEY (numero_documento)
        REFERENCES persona(numero_documento) ON DELETE CASCADE,
    CONSTRAINT fk_doctor_especialidad FOREIGN KEY (id_especialidad)
        REFERENCES especialidad(id_especialidad)
);

-- ============================================
-- TABLA: administrador (Administradores del sistema)
-- ============================================
CREATE TABLE IF NOT EXISTS administrador (
    numero_documento      VARCHAR(12) PRIMARY KEY,
    fecha_contratacion    DATE,
    nivel_acceso          VARCHAR(20),
    CONSTRAINT fk_admin_persona FOREIGN KEY (numero_documento)
        REFERENCES persona(numero_documento) ON DELETE CASCADE
);

-- ============================================
-- TABLA: horario (Horarios de atención de doctores)
-- ============================================
CREATE TABLE IF NOT EXISTS horario (
    id_horario            SERIAL PRIMARY KEY,
    numero_documento_doctor VARCHAR(12) NOT NULL,
    numero_documento_admin  VARCHAR(12) NOT NULL,
    dia_semana            VARCHAR(10) NOT NULL CHECK (dia_semana IN ('LUNES','MARTES','MIERCOLES','JUEVES','VIERNES','SABADO','DOMINGO')),
    hora_inicio           TIME NOT NULL,
    hora_fin              TIME NOT NULL,
    CONSTRAINT fk_horario_doctor FOREIGN KEY (numero_documento_doctor)
        REFERENCES doctor(numero_documento) ON DELETE CASCADE,
    CONSTRAINT fk_horario_admin FOREIGN KEY (numero_documento_admin)
        REFERENCES administrador(numero_documento)
);

-- ============================================
-- TABLA: cita (Citas médicas)
-- ============================================
CREATE TABLE IF NOT EXISTS cita (
    id_cita               SERIAL PRIMARY KEY,
    numero_documento_paciente VARCHAR(12) NOT NULL,
    numero_documento_doctor  VARCHAR(12) NOT NULL,
    fecha                 DATE NOT NULL,
    hora                  TIME NOT NULL,
    estado                VARCHAR(10) NOT NULL CHECK (estado IN ('PENDIENTE','ATENDIDA','CANCELADA')),
    CONSTRAINT fk_cita_paciente FOREIGN KEY (numero_documento_paciente)
        REFERENCES paciente(numero_documento) ON DELETE CASCADE,
    CONSTRAINT fk_cita_doctor FOREIGN KEY (numero_documento_doctor)
        REFERENCES doctor(numero_documento)
);

-- ============================================
-- TABLA: pago (Pagos de citas)
-- ============================================
CREATE TABLE IF NOT EXISTS pago (
    id_pago               SERIAL PRIMARY KEY,
    id_cita               INT NOT NULL UNIQUE,
    monto                 NUMERIC(7,2) NOT NULL CHECK (monto > 0),
    fecha                 DATE NOT NULL,
    metodo_pago           VARCHAR(15) NOT NULL CHECK (metodo_pago IN ('TARJETA','Pago_Efectivo','EFECTIVO','YAPE','PLIN')),
    estado_pago           VARCHAR(10) NOT NULL CHECK (estado_pago IN ('PENDIENTE','PAGADO','RECHAZADO')),
    CONSTRAINT fk_pago_cita FOREIGN KEY (id_cita)
        REFERENCES cita(id_cita) ON DELETE CASCADE
);

-- ============================================
-- TABLA: historiamedica (Historia clínica de pacientes)
-- ============================================
CREATE TABLE IF NOT EXISTS historiamedica (
    id_historia           SERIAL PRIMARY KEY,
    numero_documento_paciente VARCHAR(12) NOT NULL,
    numero_documento_doctor  VARCHAR(12) NOT NULL,
    fecha                 DATE NOT NULL,
    diagnostico           VARCHAR(500) NOT NULL,
    tratamiento           VARCHAR(500),
    observaciones         VARCHAR(500),
    CONSTRAINT fk_hist_paciente FOREIGN KEY (numero_documento_paciente)
        REFERENCES paciente(numero_documento) ON DELETE CASCADE,
    CONSTRAINT fk_hist_doctor FOREIGN KEY (numero_documento_doctor)
        REFERENCES doctor(numero_documento)
);

-- ============================================
-- ÍNDICES PARA OPTIMIZACIÓN DE CONSULTAS
-- ============================================
CREATE INDEX IF NOT EXISTS idx_login_rol ON login(id_rol);
CREATE INDEX IF NOT EXISTS idx_paciente_estado ON paciente(estado);
CREATE INDEX IF NOT EXISTS idx_doctor_especialidad ON doctor(id_especialidad);
CREATE INDEX IF NOT EXISTS idx_cita_paciente ON cita(numero_documento_paciente);
CREATE INDEX IF NOT EXISTS idx_cita_doctor ON cita(numero_documento_doctor);
CREATE INDEX IF NOT EXISTS idx_cita_fecha ON cita(fecha);
CREATE INDEX IF NOT EXISTS idx_cita_estado ON cita(estado);
CREATE INDEX IF NOT EXISTS idx_pago_cita ON pago(id_cita);
CREATE INDEX IF NOT EXISTS idx_pago_estado ON pago(estado_pago);
CREATE INDEX IF NOT EXISTS idx_historia_paciente ON historiamedica(numero_documento_paciente);
CREATE INDEX IF NOT EXISTS idx_historia_doctor ON historiamedica(numero_documento_doctor);
CREATE INDEX IF NOT EXISTS idx_horario_doctor ON horario(numero_documento_doctor);
