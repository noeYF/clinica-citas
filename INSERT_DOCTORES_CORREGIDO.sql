-- =====================================================
-- SCRIPT CORREGIDO - INSERCIÓN DE DOCTORES
-- =====================================================
-- DNI aleatorios válidos de 8 dígitos
-- Tipo de documento corregido (sin comillas extras)
-- =====================================================

-- =====================================================
-- PASO 1: INSERTAR ESPECIALIDADES
-- =====================================================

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

-- MEDICINA GENERAL
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('45678123', 'DNI', 'Gloria', 'Bolaños', '987654321', 'Av. Salaverry 123, Lima', 'g.bolanos@policlinico.pe'),
    ('52847396', 'DNI', 'Miguel', 'Gozar', '987654322', 'Jr. Las Flores 456, Lima', 'm.gozar@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- PEDIATRÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('75648123', 'DNI', 'Carlos', 'Ramírez', '987654323', 'Calle Los Olivos 789, Lima', 'c.ramirez@policlinico.pe'),
    ('70123984', 'DNI', 'Ana', 'Cabrera', '987654324', 'Av. Arequipa 234, Lima', 'a.cabrera@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- MEDICINA INTERNA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('61234789', 'DNI', 'Gloria', 'Rodríguez', '987654325', 'Jr. Huancayo 345, Lima', 'g.rodriguez@policlinico.pe'),
    ('58763421', 'DNI', 'Héctor', 'Salvatierra', '987654326', 'Av. La Marina 567, Lima', 'h.salvatierra@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- GINECOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('42789365', 'DNI', 'Carlos', 'Rodríguez', '987654327', 'Calle San Martín 678, Lima', 'c.rodriguez2@policlinico.pe'),
    ('53698741', 'DNI', 'Laura', 'Velarde', '987654328', 'Av. Javier Prado 890, Lima', 'l.velarde@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- OBSTETRICIA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('68741235', 'DNI', 'María', 'Palacín', '987654329', 'Jr. Cusco 901, Lima', 'm.palacin@policlinico.pe'),
    ('71236589', 'DNI', 'Manuel', 'Osorio', '987654330', 'Av. Colonial 012, Lima', 'm.osorio@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- OTORRINOLARINGOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('47852369', 'DNI', 'Mario', 'Vega', '987654331', 'Calle Lima 123, Lima', 'm.vega@policlinico.pe'),
    ('59874123', 'DNI', 'Ricardo', 'Montes', '987654332', 'Av. Brasil 234, Lima', 'r.montes@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- OFTALMOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('63214587', 'DNI', 'José', 'Ramírez', '987654333', 'Jr. Ayacucho 345, Lima', 'j.ramirez@policlinico.pe'),
    ('74123698', 'DNI', 'Tomás', 'Molina', '987654334', 'Av. Venezuela 456, Lima', 't.molina@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- ODONTOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('56987412', 'DNI', 'Luis', 'Cabrera', '987654335', 'Calle Puno 567, Lima', 'l.cabrera@policlinico.pe'),
    ('48765123', 'DNI', 'Pedro', 'Barzola', '987654336', 'Av. Tacna 678, Lima', 'p.barzola@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- PSICOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('69874523', 'DNI', 'Rosa', 'Llerena', '987654337', 'Jr. Junín 789, Lima', 'r.llerena@policlinico.pe'),
    ('51236987', 'DNI', 'Juan', 'Mathías', '987654338', 'Av. Universitaria 890, Lima', 'j.mathias@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- PSIQUIATRÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('72589631', 'DNI', 'Fernando', 'Naveda', '987654339', 'Calle Ica 901, Lima', 'f.naveda@policlinico.pe'),
    ('65874129', 'DNI', 'Elena', 'Salazar', '987654340', 'Av. Angamos 012, Lima', 'e.salazar@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- NEUROLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('58963214', 'DNI', 'Roberto', 'Málaga', '987654341', 'Jr. Moquegua 123, Lima', 'r.malaga@policlinico.pe'),
    ('47123658', 'DNI', 'Raúl', 'Julca', '987654342', 'Av. Primavera 234, Lima', 'r.julca@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- MEDICINA FÍSICA Y REHABILITACIÓN
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('73214896', 'DNI', 'Jorge', 'Camargo', '987654343', 'Calle Tacna 345, Lima', 'j.camargo@policlinico.pe'),
    ('64789523', 'DNI', 'Víctor', 'Rodríguez', '987654344', 'Av. Paseo República 456, Lima', 'v.rodriguez@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- NUTRICIÓN
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('51478963', 'DNI', 'Sofía', 'Lucicch', '987654345', 'Jr. Ucayali 567, Lima', 's.lucicch@policlinico.pe'),
    ('69852314', 'DNI', 'Mónica', 'Rengifo', '987654346', 'Av. Aviación 678, Lima', 'm.rengifo@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- CARDIOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('72369854', 'DNI', 'Julio', 'Pintado', '987654347', 'Calle Huancavelica 789, Lima', 'j.pintado@policlinico.pe'),
    ('58741236', 'DNI', 'Andrés', 'Llerena', '987654348', 'Av. San Luis 890, Lima', 'a.llerena@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- CIRUGÍA CARDIOVASCULAR
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('46987532', 'DNI', 'Jorge', 'Valverde', '987654349', 'Jr. Apurímac 901, Lima', 'j.valverde@policlinico.pe'),
    ('75896321', 'DNI', 'Héctor', 'Córdova', '987654350', 'Av. Benavides 012, Lima', 'h.cordova@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- NEUMOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('63258741', 'DNI', 'Alberto', 'Yabar', '987654351', 'Calle Piura 123, Lima', 'a.yabar@policlinico.pe'),
    ('54789632', 'DNI', 'Sergio', 'Palomino', '987654352', 'Av. Caminos Inca 234, Lima', 's.palomino@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- GASTROENTEROLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('71236548', 'DNI', 'Víctor', 'Rodríguez', '987654353', 'Jr. Amazonas 345, Lima', 'v.rodriguez2@policlinico.pe'),
    ('68523147', 'DNI', 'Pablo', 'Salvatte', '987654354', 'Av. Petit Thouars 456, Lima', 'p.salvatte@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- REUMATOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('49876532', 'DNI', 'Esteban', 'Camargo', '987654355', 'Calle Loreto 567, Lima', 'e.camargo@policlinico.pe'),
    ('57412369', 'DNI', 'Ricardo', 'Mendoza', '987654356', 'Av. Comandante 678, Lima', 'r.mendoza@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- TRAUMATOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('74125896', 'DNI', 'Walter', 'Matta', '987654357', 'Jr. Callao 789, Lima', 'w.matta@policlinico.pe'),
    ('62587413', 'DNI', 'Raúl', 'Dueñas', '987654358', 'Av. Túpac Amaru 890, Lima', 'r.duenas@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- CIRUGÍA GENERAL
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('53698742', 'DNI', 'Mario', 'Delgado', '987654359', 'Calle Ancash 901, Lima', 'm.delgado@policlinico.pe'),
    ('69874125', 'DNI', 'Felipe', 'Vásquez', '987654360', 'Av. Arequipa 012, Lima', 'f.vasquez@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- UROLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('48523697', 'DNI', 'Ricardo', 'Lllana', '987654361', 'Jr. Huánuco 123, Lima', 'r.lllana@policlinico.pe'),
    ('76541238', 'DNI', 'Gustavo', 'Lazo', '987654362', 'Av. La Fontana 234, Lima', 'g.lazo@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- DERMATOLOGÍA
INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
VALUES
    ('51963847', 'DNI', 'Juan', 'Silupu', '987654363', 'Calle San Borja 345, Lima', 'j.silupu@policlinico.pe'),
    ('67852394', 'DNI', 'Martín', 'Cruz', '987654364', 'Av. Canadá 456, Lima', 'm.cruz@policlinico.pe')
ON CONFLICT (numero_documento) DO NOTHING;

-- =====================================================
-- PASO 3: INSERTAR DOCTORES
-- =====================================================

-- MEDICINA GENERAL
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('45678123', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina General'), '100001', '2020-01-15'),
    ('52847396', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina General'), '100002', '2020-02-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- PEDIATRÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('75648123', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Pediatría'), '100003', '2019-03-10'),
    ('70123984', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Pediatría'), '100004', '2019-04-25')
ON CONFLICT (numero_documento) DO NOTHING;

-- MEDICINA INTERNA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('61234789', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina Interna'), '100005', '2018-05-30'),
    ('58763421', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina Interna'), '100006', '2018-06-15')
ON CONFLICT (numero_documento) DO NOTHING;

-- GINECOLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('42789365', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Ginecología'), '100007', '2017-07-20'),
    ('53698741', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Ginecología'), '100008', '2017-08-05')
ON CONFLICT (numero_documento) DO NOTHING;

-- OBSTETRICIA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('68741235', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Obstetricia'), '100009', '2016-09-10'),
    ('71236589', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Obstetricia'), '100010', '2016-10-25')
ON CONFLICT (numero_documento) DO NOTHING;

-- OTORRINOLARINGOLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('47852369', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Otorrinolaringología'), '100011', '2021-01-15'),
    ('59874123', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Otorrinolaringología'), '100012', '2021-02-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- OFTALMOLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('63214587', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Oftalmología'), '100013', '2020-03-25'),
    ('74123698', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Oftalmología'), '100014', '2020-04-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- ODONTOLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('56987412', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Odontología'), '100015', '2019-05-05'),
    ('48765123', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Odontología'), '100016', '2019-06-10')
ON CONFLICT (numero_documento) DO NOTHING;

-- PSICOLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('69874523', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Psicología'), '100017', '2018-07-15'),
    ('51236987', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Psicología'), '100018', '2018-08-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- PSIQUIATRÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('72589631', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Psiquiatría'), '100019', '2017-09-25'),
    ('65874129', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Psiquiatría'), '100020', '2017-10-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- NEUROLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('58963214', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Neurología'), '100021', '2016-11-05'),
    ('47123658', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Neurología'), '100022', '2016-12-10')
ON CONFLICT (numero_documento) DO NOTHING;

-- MEDICINA FÍSICA Y REHABILITACIÓN
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('73214896', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina Física y Rehabilitación'), '100023', '2021-03-15'),
    ('64789523', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina Física y Rehabilitación'), '100024', '2021-04-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- NUTRICIÓN
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('51478963', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Nutrición'), '100025', '2020-05-25'),
    ('69852314', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Nutrición'), '100026', '2020-06-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- CARDIOLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('72369854', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cardiología'), '100027', '2019-07-05'),
    ('58741236', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cardiología'), '100028', '2019-08-10')
ON CONFLICT (numero_documento) DO NOTHING;

-- CIRUGÍA CARDIOVASCULAR
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('46987532', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cirugía Cardiovascular'), '100029', '2018-09-15'),
    ('75896321', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cirugía Cardiovascular'), '100030', '2018-10-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- NEUMOLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('63258741', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Neumología'), '100031', '2017-11-25'),
    ('54789632', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Neumología'), '100032', '2017-12-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- GASTROENTEROLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('71236548', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Gastroenterología'), '100033', '2021-05-05'),
    ('68523147', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Gastroenterología'), '100034', '2021-06-10')
ON CONFLICT (numero_documento) DO NOTHING;

-- REUMATOLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('49876532', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Reumatología'), '100035', '2020-07-15'),
    ('57412369', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Reumatología'), '100036', '2020-08-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- TRAUMATOLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('74125896', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Traumatología'), '100037', '2019-09-25'),
    ('62587413', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Traumatología'), '100038', '2019-10-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- CIRUGÍA GENERAL
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('53698742', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cirugía General'), '100039', '2018-11-05'),
    ('69874125', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Cirugía General'), '100040', '2018-12-10')
ON CONFLICT (numero_documento) DO NOTHING;

-- UROLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('48523697', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Urología'), '100041', '2021-07-15'),
    ('76541238', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Urología'), '100042', '2021-08-20')
ON CONFLICT (numero_documento) DO NOTHING;

-- DERMATOLOGÍA
INSERT INTO doctor (numero_documento, id_especialidad, num_colegiatura, fecha_contratacion)
VALUES
    ('51963847', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Dermatología'), '100043', '2020-09-25'),
    ('67852394', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Dermatología'), '100044', '2020-10-30')
ON CONFLICT (numero_documento) DO NOTHING;

-- =====================================================
-- VERIFICACIÓN
-- =====================================================

SELECT COUNT(*) AS total_especialidades FROM especialidad;
SELECT COUNT(*) AS total_doctores FROM doctor;

SELECT
    e.nombre_especialidad,
    COUNT(d.numero_documento) AS cantidad_doctores
FROM especialidad e
LEFT JOIN doctor d ON e.id_especialidad = d.id_especialidad
GROUP BY e.id_especialidad, e.nombre_especialidad
ORDER BY e.nombre_especialidad;

-- =====================================================
-- FIN DEL SCRIPT
-- =====================================================
