-- =====================================================
-- SCRIPT DE INSERCIÓN DE DOCTORES - POLICLÍNICO NSSC
-- =====================================================
-- Este script inserta todas las especialidades y doctores
-- necesarios para el sistema de citas médicas.
--
-- IMPORTANTE: Ejecutar en PostgreSQL
-- =====================================================

-- =====================================================
-- PASO 1: INSERTAR ESPECIALIDADES
-- =====================================================
-- Solo inserta si no existen (evita duplicados)

INSERT INTO especialidad (nombre_especialidad)
VALUES
    ('Medicina General'),
    ('Pediatría'),
    ('Medicina Interna'),
    ('Ginecología'),
    ('Obstetricia'),
    ('Otorrinolaringología'),
    ('Oftalmología'),
    ('Odontología'),
    ('Psicología'),
    ('Psiquiatría'),
    ('Neurología'),
    ('Medicina Física y Rehabilitación'),
    ('Nutrición'),
    ('Cardiología'),
    ('Cirugía Cardiovascular'),
    ('Neumología'),
    ('Gastroenterología'),
    ('Reumatología'),
    ('Traumatología'),
    ('Cirugía General'),
    ('Urología'),
    ('Dermatología')
ON CONFLICT (nombre_especialidad) DO NOTHING;

-- =====================================================
-- PASO 2: INSERTAR PERSONAS (DOCTORES)
-- =====================================================
-- Datos personales de todos los doctores
-- DNI generados de forma correlativa para evitar duplicados

-- MEDICINA GENERAL
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000001', 'DNI', 'Gloria', 'Bolaños', '987654321', 'Av. Salaverry 123, Lima', 'g.bolanos@policlinico.pe'),
    ('40000002', 'DNI', 'Miguel', 'Gozar', '987654322', 'Jr. Las Flores 456, Lima', 'm.gozar@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- PEDIATRÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000003', 'DNI', 'Carlos', 'Ramírez', '987654323', 'Calle Los Olivos 789, Lima', 'c.ramirez@policlinico.pe'),
    ('40000004', 'DNI', 'Ana', 'Cabrera', '987654324', 'Av. Arequipa 234, Lima', 'a.cabrera@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- MEDICINA INTERNA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000005', 'DNI', 'Gloria', 'Rodríguez', '987654325', 'Jr. Huancayo 345, Lima', 'g.rodriguez@policlinico.pe'),
    ('40000006', 'DNI', 'Héctor', 'Salvatierra', '987654326', 'Av. La Marina 567, Lima', 'h.salvatierra@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- GINECOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000007', 'DNI', 'Carlos', 'Rodríguez', '987654327', 'Calle San Martín 678, Lima', 'c.rodriguez2@policlinico.pe'),
    ('40000008', 'DNI', 'Laura', 'Velarde', '987654328', 'Av. Javier Prado 890, Lima', 'l.velarde@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- OBSTETRICIA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000009', 'DNI', 'María', 'Palacín', '987654329', 'Jr. Cusco 901, Lima', 'm.palacin@policlinico.pe'),
    ('40000010', 'DNI', 'Manuel', 'Osorio', '987654330', 'Av. Colonial 012, Lima', 'm.osorio@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- OTORRINOLARINGOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000011', 'DNI', 'Mario', 'Vega', '987654331', 'Calle Lima 123, Lima', 'm.vega@policlinico.pe'),
    ('40000012', 'DNI', 'Ricardo', 'Montes', '987654332', 'Av. Brasil 234, Lima', 'r.montes@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- OFTALMOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000013', 'DNI', 'José', 'Ramírez', '987654333', 'Jr. Ayacucho 345, Lima', 'j.ramirez@policlinico.pe'),
    ('40000014', 'DNI', 'Tomás', 'Molina', '987654334', 'Av. Venezuela 456, Lima', 't.molina@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- ODONTOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000015', 'DNI', 'Luis', 'Cabrera', '987654335', 'Calle Puno 567, Lima', 'l.cabrera@policlinico.pe'),
    ('40000016', 'DNI', 'Pedro', 'Barzola', '987654336', 'Av. Tacna 678, Lima', 'p.barzola@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- PSICOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000017', 'DNI', 'Rosa', 'Llerena', '987654337', 'Jr. Junín 789, Lima', 'r.llerena@policlinico.pe'),
    ('40000018', 'DNI', 'Juan', 'Mathías', '987654338', 'Av. Universitaria 890, Lima', 'j.mathias@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- PSIQUIATRÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000019', 'DNI', 'Fernando', 'Naveda', '987654339', 'Calle Ica 901, Lima', 'f.naveda@policlinico.pe'),
    ('40000020', 'DNI', 'Elena', 'Salazar', '987654340', 'Av. Angamos 012, Lima', 'e.salazar@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- NEUROLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000021', 'DNI', 'Roberto', 'Málaga', '987654341', 'Jr. Moquegua 123, Lima', 'r.malaga@policlinico.pe'),
    ('40000022', 'DNI', 'Raúl', 'Julca', '987654342', 'Av. Primavera 234, Lima', 'r.julca@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- MEDICINA FÍSICA Y REHABILITACIÓN
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000023', 'DNI', 'Jorge', 'Camargo', '987654343', 'Calle Tacna 345, Lima', 'j.camargo@policlinico.pe'),
    ('40000024', 'DNI', 'Víctor', 'Rodríguez', '987654344', 'Av. Paseo de la República 456, Lima', 'v.rodriguez@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- NUTRICIÓN
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000025', 'DNI', 'Sofía', 'Lucicch', '987654345', 'Jr. Ucayali 567, Lima', 's.lucicch@policlinico.pe'),
    ('40000026', 'DNI', 'Mónica', 'Rengifo', '987654346', 'Av. Aviación 678, Lima', 'm.rengifo@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- CARDIOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000027', 'DNI', 'Julio', 'Pintado', '987654347', 'Calle Huancavelica 789, Lima', 'j.pintado@policlinico.pe'),
    ('40000028', 'DNI', 'Andrés', 'Llerena', '987654348', 'Av. San Luis 890, Lima', 'a.llerena@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- CIRUGÍA CARDIOVASCULAR
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000029', 'DNI', 'Jorge', 'Valverde', '987654349', 'Jr. Apurímac 901, Lima', 'j.valverde@policlinico.pe'),
    ('40000030', 'DNI', 'Héctor', 'Córdova', '987654350', 'Av. Benavides 012, Lima', 'h.cordova@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- NEUMOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000031', 'DNI', 'Alberto', 'Yabar', '987654351', 'Calle Piura 123, Lima', 'a.yabar@policlinico.pe'),
    ('40000032', 'DNI', 'Sergio', 'Palomino', '987654352', 'Av. Caminos del Inca 234, Lima', 's.palomino@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- GASTROENTEROLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000033', 'DNI', 'Víctor', 'Rodríguez', '987654353', 'Jr. Amazonas 345, Lima', 'v.rodriguez2@policlinico.pe'),
    ('40000034', 'DNI', 'Pablo', 'Salvatte', '987654354', 'Av. Petit Thouars 456, Lima', 'p.salvatte@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- REUMATOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000035', 'DNI', 'Esteban', 'Camargo', '987654355', 'Calle Loreto 567, Lima', 'e.camargo@policlinico.pe'),
    ('40000036', 'DNI', 'Ricardo', 'Mendoza', '987654356', 'Av. Comandante Espinar 678, Lima', 'r.mendoza@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- TRAUMATOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000037', 'DNI', 'Walter', 'Matta', '987654357', 'Jr. Callao 789, Lima', 'w.matta@policlinico.pe'),
    ('40000038', 'DNI', 'Raúl', 'Dueñas', '987654358', 'Av. Túpac Amaru 890, Lima', 'r.duenas@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- CIRUGÍA GENERAL
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000039', 'DNI', 'Mario', 'Delgado', '987654359', 'Calle Ancash 901, Lima', 'm.delgado@policlinico.pe'),
    ('40000040', 'DNI', 'Felipe', 'Vásquez', '987654360', 'Av. Arequipa 012, Lima', 'f.vasquez@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- UROLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000041', 'DNI', 'Ricardo', 'Lllana', '987654361', 'Jr. Huánuco 123, Lima', 'r.lllana@policlinico.pe'),
    ('40000042', 'DNI', 'Gustavo', 'Lazo', '987654362', 'Av. La Fontana 234, Lima', 'g.lazo@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- DERMATOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('40000043', 'DNI', 'Juan', 'Silupu', '987654363', 'Calle San Borja 345, Lima', 'j.silupu@policlinico.pe'),
    ('40000044', 'DNI', 'Martín', 'Cruz', '987654364', 'Av. Canadá 456, Lima', 'm.cruz@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- =====================================================
-- PASO 3: INSERTAR DOCTORES
-- =====================================================
-- Relaciona las personas con sus especialidades
-- num_colegiatura generado de forma correlativa

-- MEDICINA GENERAL (id_especialidad = 1)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000001', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina General'), '100001', '2020-01-15'),
    ('40000002', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina General'), '100002', '2020-02-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- PEDIATRÍA (id_especialidad = 2)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000003', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Pediatría'), '100003', '2019-03-10'),
    ('40000004', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Pediatría'), '100004', '2019-04-25')
ON CONFLICT (numero_documento) DO NOTHING;

-- MEDICINA INTERNA (id_especialidad = 3)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000005', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina Interna'), '100005', '2018-05-30'),
    ('40000006', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina Interna'), '100006', '2018-06-15')
ON CONFLICT (numero_documento) DO NOTHING;

-- GINECOLOGÍA (id_especialidad = 4)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000007', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Ginecología'), '100007', '2017-07-20'),
    ('40000008', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Ginecología'), '100008', '2017-08-05')
ON CONFLICT (numero_documento) DO NOTHING;

-- OBSTETRICIA (id_especialidad = 5)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000009', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Obstetricia'), '100009', '2016-09-10'),
    ('40000010', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Obstetricia'), '100010', '2016-10-25')
ON CONFLICT (numero_documento) DO NOTHING;

-- OTORRINOLARINGOLOGÍA (id_especialidad = 6)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000011', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Otorrinolaringología'), '100011', '2021-01-15'),
    ('40000012', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Otorrinolaringología'), '100012', '2021-02-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- OFTALMOLOGÍA (id_especialidad = 7)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000013', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Oftalmología'), '100013', '2020-03-25'),
    ('40000014', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Oftalmología'), '100014', '2020-04-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- ODONTOLOGÍA (id_especialidad = 8)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000015', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Odontología'), '100015', '2019-05-05'),
    ('40000016', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Odontología'), '100016', '2019-06-10')
ON CONFLICT (numero_documento) DO NOTHING;

-- PSICOLOGÍA (id_especialidad = 9)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000017', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Psicología'), '100017', '2018-07-15'),
    ('40000018', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Psicología'), '100018', '2018-08-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- PSIQUIATRÍA (id_especialidad = 10)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000019', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Psiquiatría'), '100019', '2017-09-25'),
    ('40000020', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Psiquiatría'), '100020', '2017-10-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- NEUROLOGÍA (id_especialidad = 11)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000021', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Neurología'), '100021', '2016-11-05'),
    ('40000022', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Neurología'), '100022', '2016-12-10')
ON CONFLICT (numero_documento) DO NOTHING;

-- MEDICINA FÍSICA Y REHABILITACIÓN (id_especialidad = 12)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000023', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina Física y Rehabilitación'), '100023', '2021-03-15'),
    ('40000024', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina Física y Rehabilitación'), '100024', '2021-04-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- NUTRICIÓN (id_especialidad = 13)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000025', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Nutrición'), '100025', '2020-05-25'),
    ('40000026', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Nutrición'), '100026', '2020-06-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- CARDIOLOGÍA (id_especialidad = 14)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000027', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cardiología'), '100027', '2019-07-05'),
    ('40000028', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cardiología'), '100028', '2019-08-10')
ON CONFLICT (numero_documento) DO NOTHING;

-- CIRUGÍA CARDIOVASCULAR (id_especialidad = 15)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000029', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cirugía Cardiovascular'), '100029', '2018-09-15'),
    ('40000030', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cirugía Cardiovascular'), '100030', '2018-10-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- NEUMOLOGÍA (id_especialidad = 16)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000031', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Neumología'), '100031', '2017-11-25'),
    ('40000032', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Neumología'), '100032', '2017-12-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- GASTROENTEROLOGÍA (id_especialidad = 17)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000033', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Gastroenterología'), '100033', '2021-05-05'),
    ('40000034', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Gastroenterología'), '100034', '2021-06-10')
ON CONFLICT (numero_documento) DO NOTHING;

-- REUMATOLOGÍA (id_especialidad = 18)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000035', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Reumatología'), '100035', '2020-07-15'),
    ('40000036', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Reumatología'), '100036', '2020-08-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- TRAUMATOLOGÍA (id_especialidad = 19)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000037', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Traumatología'), '100037', '2019-09-25'),
    ('40000038', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Traumatología'), '100038', '2019-10-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- CIRUGÍA GENERAL (id_especialidad = 20)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000039', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cirugía General'), '100039', '2018-11-05'),
    ('40000040', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cirugía General'), '100040', '2018-12-10')
ON CONFLICT (numero_documento) DO NOTHING;

-- UROLOGÍA (id_especialidad = 21)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000041', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Urología'), '100041', '2021-07-15'),
    ('40000042', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Urología'), '100042', '2021-08-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- DERMATOLOGÍA (id_especialidad = 22)
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('40000043', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Dermatología'), '100043', '2020-09-25'),
    ('40000044', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Dermatología'), '100044', '2020-10-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- =====================================================
-- VERIFICACIÓN DE INSERCIÓN
-- =====================================================
-- Ejecutar estos queries para verificar que todo se insertó correctamente

-- Contar especialidades insertadas (debería ser 22)
SELECT COUNT(*) AS total_especialidades FROM especialidad;

-- Contar personas insertadas (debería ser 44)
SELECT COUNT(*) AS total_personas_doctores FROM persona WHERE numero_documento LIKE '40000%';

-- Contar doctores insertados (debería ser 44)
SELECT COUNT(*) AS total_doctores FROM doctor;

-- Ver doctores por especialidad
SELECT
    e.nombre_especialidad,
    COUNT(d.numero_documento) AS cantidad_doctores
FROM especialidad e
LEFT JOIN doctor d ON e.id_especialidad = d.id_especialidad
GROUP BY e.id_especialidad, e.nombre_especialidad
ORDER BY e.nombre_especialidad;

-- Ver listado completo de doctores con sus datos
SELECT
    d.numero_documento,
    p.nombre,
    p.apellido,
    e.nombre_especialidad,
    d.num_colegiatura,
    d.fecha_contratacion,
    p.correo
FROM doctor d
INNER JOIN persona p ON d.numero_documento = p.numero_documento
INNER JOIN especialidad e ON d.id_especialidad = e.id_especialidad
ORDER BY e.nombre_especialidad, p.apellido, p.nombre;

-- =====================================================
-- FIN DEL SCRIPT
-- =====================================================
-- Total de registros insertados:
-- - 22 Especialidades
-- - 44 Personas (doctores)
-- - 44 Doctores
--
-- TODOS los doctores tienen sus relaciones correctamente establecidas
-- y están listos para ser usados en:
-- - Formularios de citas
-- - Reportes filtrados
-- - Asignación de horarios
-- - Búsquedas en el panel de administración
-- =====================================================
