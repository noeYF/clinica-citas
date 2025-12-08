# Guía de Instalación de Doctores - Policlínico NSSC

## 📋 Resumen

Este script inserta **44 doctores** en **22 especialidades** diferentes en la base de datos PostgreSQL.

**Archivo**: `INSERT_DOCTORES_COMPLETO.sql`

---

## 🎯 Doctores por Especialidad

| Especialidad | Doctores | Cantidad |
|--------------|----------|----------|
| Medicina General | Dra. G. Bolaños, Dr. M. Gozar | 2 |
| Pediatría | Dr. Ramírez, Dra. Cabrera | 2 |
| Medicina Interna | Dra. Gloria Rodríguez, Dr. H. Salvatierra | 2 |
| Ginecología | Dr. C. Rodríguez, Dra. L. Velarde | 2 |
| Obstetricia | Lic. M. Palacín, Lic. M. Osorio | 2 |
| Otorrinolaringología | Dr. M. Vega, Dr. R. Montes | 2 |
| Oftalmología | Dr. Ramírez, Dr. T. Molina | 2 |
| Odontología | Dr. Cabrera, Dr. Barzola | 2 |
| Psicología | Lic. R. Llerena, Lic. Mathías | 2 |
| Psiquiatría | Dr. Naveda, Dra. E. Salazar | 2 |
| Neurología | Dr. Málaga, Dr. R. Julca | 2 |
| Medicina Física y Rehabilitación | Dr. Camargo, Dr. V. Rodríguez | 2 |
| Nutrición | Lic. S. Lucicch, Lic. M. Rengifo | 2 |
| Cardiología | Dr. J. Pintado, Dr. Llerena | 2 |
| Cirugía Cardiovascular | Dr. J. Valverde, Dr. H. Córdova | 2 |
| Neumología | Dr. Yabar, Dr. Palomino | 2 |
| Gastroenterología | Dr. V. Rodríguez, Dr. P. Salvatte | 2 |
| Reumatología | Dr. Camargo, Dr. R. Mendoza | 2 |
| Traumatología | Dr. W. Matta, Dr. Dueñas | 2 |
| Cirugía General | Dr. Delgado, Dr. Vásquez | 2 |
| Urología | Dr. R. Lllana, Dr. Lazo | 2 |
| Dermatología | Dr. J. Silupu, Dr. Cruz | 2 |
| **TOTAL** | | **44 doctores** |

---

## 📦 Datos Insertados

El script inserta:

1. **22 Especialidades** en la tabla `especialidad`
2. **44 Personas** en la tabla `persona` (datos personales de los doctores)
3. **44 Doctores** en la tabla `doctor` (relación con especialidades)

### Rangos de DNI

Todos los doctores tienen DNI en el rango: **40000001 - 40000044**

Esto evita conflictos con:
- Pacientes (rango diferente)
- Administradores (rango diferente)
- Datos existentes

---

## 🚀 Cómo Ejecutar el Script

### Opción 1: Desde pgAdmin (Recomendado)

1. **Abrir pgAdmin 4**

2. **Conectarse a la base de datos**:
   - Server: localhost
   - Database: `clinica_bd`
   - Port: 5432

3. **Abrir Query Tool**:
   - Click derecho en `clinica_bd`
   - Seleccionar "Query Tool"

4. **Cargar el script**:
   - Click en el ícono "Open File" (carpeta)
   - Navegar a: `c:\Users\Usuario\Documents\Integrador1\clinica-citas\`
   - Seleccionar: `INSERT_DOCTORES_COMPLETO.sql`

5. **Ejecutar el script**:
   - Click en el botón "Execute" (▶️) o presionar F5

6. **Verificar resultados**:
   - Revisar la salida en la pestaña "Messages"
   - Debe decir: `INSERT 0 22`, `INSERT 0 44`, etc.

### Opción 2: Desde línea de comandos

```bash
# Navegar al directorio del proyecto
cd c:\Users\Usuario\Documents\Integrador1\clinica-citas

# Ejecutar el script con psql
psql -U postgres -d clinica_bd -f INSERT_DOCTORES_COMPLETO.sql

# Ingresar la contraseña de PostgreSQL cuando se solicite
```

### Opción 3: Desde DBeaver

1. Abrir DBeaver
2. Conectarse a `clinica_bd`
3. Click derecho en la conexión → "SQL Editor" → "Open SQL Script"
4. Seleccionar `INSERT_DOCTORES_COMPLETO.sql`
5. Click en "Execute SQL Script" (▶️)

---

## ✅ Verificación de la Instalación

### Paso 1: Contar Especialidades

```sql
SELECT COUNT(*) AS total_especialidades FROM especialidad;
```

**Resultado esperado**: 22

### Paso 2: Contar Doctores

```sql
SELECT COUNT(*) AS total_doctores FROM doctor;
```

**Resultado esperado**: 44

### Paso 3: Ver Doctores por Especialidad

```sql
SELECT
    e.nombre_especialidad,
    COUNT(d.numero_documento) AS cantidad_doctores
FROM especialidad e
LEFT JOIN doctor d ON e.id_especialidad = d.id_especialidad
GROUP BY e.id_especialidad, e.nombre_especialidad
ORDER BY e.nombre_especialidad;
```

**Resultado esperado**: Cada especialidad debe tener 2 doctores

### Paso 4: Listar Todos los Doctores

```sql
SELECT
    d.numero_documento AS DNI,
    p.nombre || ' ' || p.apellido AS Doctor,
    e.nombre_especialidad AS Especialidad,
    d.num_colegiatura AS Colegiatura,
    d.fecha_contratacion AS Contratacion
FROM doctor d
INNER JOIN persona p ON d.numero_documento = p.numero_documento
INNER JOIN especialidad e ON d.id_especialidad = e.id_especialidad
ORDER BY e.nombre_especialidad, p.apellido, p.nombre;
```

**Resultado esperado**: Lista de 44 doctores ordenados por especialidad

---

## 🔧 Backend - Configuración Automática

### ✅ El Backend Ya Está Listo

**No necesitas modificar ningún archivo de código Java**. El sistema ya está configurado para:

#### 1. Cargar Doctores Automáticamente

**Archivo**: `DoctorRepository.java`

```java
public interface DoctorRepository extends JpaRepository<Doctor, String> {
    List<Doctor> findByIdEspecialidad(Integer idEspecialidad);
    boolean existsByNumColegiatura(String numColegiatura);
}
```

El método `findAll()` heredado de `JpaRepository` carga automáticamente todos los doctores de la BD.

#### 2. Mostrar en Formularios

**Archivo**: `PanelAdminController.java`

Todos los métodos GET ya cargan la lista de doctores:

```java
model.addAttribute("doctores", doctorRepository.findAll());
```

Esto hace que los doctores aparezcan automáticamente en:
- ✅ Modal "Nueva Cita"
- ✅ Modal "Reprogramar Cita"
- ✅ Modal "Crear Horario"
- ✅ Filtros de reportes

#### 3. Filtros de Reportes

El endpoint `/panelAdmin/reportes/preview` ya filtra por doctor correctamente:

```java
if (doctor != null && !doctor.trim().isEmpty()) {
    String doctorDni = doctor.trim();
    citasFiltradas = citasFiltradas.stream()
            .filter(c -> c.getNumeroDocumentoDoctor() != null &&
                       c.getNumeroDocumentoDoctor().equals(doctorDni))
            .toList();
}
```

#### 4. Búsqueda de Citas

El endpoint `/panelAdmin/citas/buscar` busca por nombre y DNI del doctor:

```java
// Buscar por nombre del doctor
if (c.getDoctor() != null && c.getDoctor().getPersona() != null) {
    String nombreDoctor = c.getDoctor().getPersona().getNombre() + " " +
                         c.getDoctor().getPersona().getApellido();
    if (nombreDoctor.toLowerCase().contains(search.toLowerCase())) {
        return true;
    }
}
```

---

## 🎨 Frontend - Sin Cambios Necesarios

### ✅ Los Templates Ya Están Listos

Los templates Thymeleaf usan iteración dinámica:

**Ejemplo en `PanelAdministrador.html`**:

```html
<!-- Modal Nueva Cita - Select de Doctores -->
<select name="numeroDocumentoDoctor" required>
    <option value="">Seleccione un doctor</option>
    <option th:each="doctor : ${doctores}"
            th:value="${doctor.numeroDocumento}"
            th:text="${doctor.persona.nombre + ' ' + doctor.persona.apellido + ' - ' + doctor.especialidad.nombreEspecialidad}">
    </option>
</select>
```

Esto se llena automáticamente con todos los doctores de la BD.

---

## 🧪 Pruebas Después de la Instalación

### Prueba 1: Verificar Doctores en Modal "Nueva Cita"

1. Iniciar la aplicación: `./mvnw spring-boot:run`
2. Ir a: `http://localhost:8080/panelAdmin`
3. Click en "Citas" (menú lateral)
4. Click en botón "+ Nueva Cita"
5. **Verificar**: El select de doctores debe mostrar 44 doctores organizados por especialidad

### Prueba 2: Verificar Doctores en Modal "Crear Horario"

1. Click en "Gestión de Horarios" (menú lateral)
2. Click en botón "+ Crear Horario"
3. **Verificar**: El select de doctores debe mostrar 44 doctores

### Prueba 3: Verificar Filtro de Reportes

1. Click en "Reportes" (menú lateral)
2. En el campo "DNI del Doctor" ingresar: `40000001`
3. Click en "🖨️ Generar Reporte Filtrado"
4. **Verificar**: Debe mostrar las citas de la Dra. G. Bolaños

### Prueba 4: Verificar Búsqueda de Citas por Doctor

1. Ir a: `http://localhost:8080/panelAdmin/citas/buscar?searchTerm=Bolaños`
2. **Verificar**: Debe mostrar las citas de la Dra. G. Bolaños

### Prueba 5: Verificar Todas las Especialidades

```sql
-- Ejecutar en pgAdmin para ver cobertura completa
SELECT
    e.nombre_especialidad,
    STRING_AGG(p.nombre || ' ' || p.apellido, ', ' ORDER BY p.apellido) AS doctores
FROM especialidad e
INNER JOIN doctor d ON e.id_especialidad = d.id_especialidad
INNER JOIN persona p ON d.numero_documento = p.numero_documento
GROUP BY e.id_especialidad, e.nombre_especialidad
ORDER BY e.nombre_especialidad;
```

**Resultado esperado**: Cada especialidad con 2 doctores listados

---

## 🛡️ Características de Seguridad del Script

### ✅ Evita Duplicados

```sql
ON CONFLICT (numero_documento) DO NOTHING;
ON CONFLICT (nombre_especialidad) DO NOTHING;
```

Si ejecutas el script múltiples veces, NO se duplicarán los registros.

### ✅ No Rompe Datos Existentes

El script usa DNI únicos (40000001-40000044) que no interfieren con:
- Pacientes existentes
- Administradores existentes
- Otros doctores que ya existan

### ✅ Usa Subconsultas para Especialidades

```sql
INSERT INTO doctor (numero_documento, id_especialidad, ...)
VALUES
    ('40000001', (SELECT id_especialidad FROM especialidad WHERE nombre_especialidad = 'Medicina General'), ...);
```

Esto asegura que siempre se use el ID correcto de la especialidad, sin importar el orden de inserción.

---

## 📊 Estructura de Datos

### Tabla: `persona`

| Campo | Tipo | Ejemplo |
|-------|------|---------|
| numero_documento | VARCHAR(12) | 40000001 |
| tipo_documento | VARCHAR(3) | DNI |
| nombre | VARCHAR(25) | Gloria |
| apellido | VARCHAR(25) | Bolaños |
| celular | VARCHAR(9) | 987654321 |
| direccion | VARCHAR(70) | Av. Salaverry 123, Lima |
| correo | VARCHAR(50) | g.bolanos@policlinico.pe |

### Tabla: `doctor`

| Campo | Tipo | Ejemplo |
|-------|------|---------|
| numero_documento | VARCHAR(12) | 40000001 (FK a persona) |
| id_especialidad | INTEGER | 1 (FK a especialidad) |
| num_colegiatura | VARCHAR(9) | 100001 |
| fecha_contratacion | DATE | 2020-01-15 |

### Tabla: `especialidad`

| Campo | Tipo | Ejemplo |
|-------|------|---------|
| id_especialidad | SERIAL | 1 (auto-generado) |
| nombre_especialidad | VARCHAR(50) | Medicina General |

---

## ⚠️ Solución de Problemas

### Error: "duplicate key value violates unique constraint"

**Causa**: Ya existen doctores con esos DNI en la base de datos.

**Solución**:
```sql
-- Verificar doctores existentes
SELECT numero_documento FROM doctor WHERE numero_documento LIKE '40000%';

-- Si quieres eliminarlos para reinsertar (¡CUIDADO!)
DELETE FROM doctor WHERE numero_documento LIKE '40000%';
DELETE FROM persona WHERE numero_documento LIKE '40000%';

-- Luego ejecutar el script nuevamente
```

### Error: "relation especialidad does not exist"

**Causa**: La tabla especialidad no existe.

**Solución**: Crear las tablas primero ejecutando el script de creación de schema.

### Error: "insert or update on table doctor violates foreign key constraint"

**Causa**: La especialidad referenciada no existe.

**Solución**: Asegurarse de que las especialidades se insertan primero (ya está en el script).

### Los doctores no aparecen en el select

**Causa**: El backend no se reinició después de insertar los datos.

**Solución**:
```bash
# Detener la aplicación (Ctrl+C)
# Iniciar nuevamente
./mvnw spring-boot:run
```

---

## 📝 Checklist de Instalación

Antes de ejecutar el script:

- [ ] PostgreSQL está corriendo en puerto 5432
- [ ] La base de datos `clinica_bd` existe
- [ ] Las tablas `persona`, `doctor`, `especialidad` existen
- [ ] Tienes permisos de escritura en la base de datos

Después de ejecutar el script:

- [ ] 22 especialidades insertadas (verificar con query)
- [ ] 44 doctores insertados (verificar con query)
- [ ] Cada especialidad tiene 2 doctores (verificar con query)
- [ ] Los doctores aparecen en los selects del frontend
- [ ] Los filtros de reportes funcionan
- [ ] La búsqueda de citas por doctor funciona

---

## 🎯 Resultado Final

Después de ejecutar este script, tu sistema tendrá:

✅ **22 especialidades médicas** completamente cubiertas
✅ **44 doctores** distribuidos equitativamente (2 por especialidad)
✅ **Formularios automáticos** que muestran todos los doctores
✅ **Reportes filtrados** por cualquier doctor o especialidad
✅ **Búsqueda de citas** por nombre o DNI del doctor
✅ **Asignación de horarios** a cualquier doctor
✅ **Sistema 100% funcional** sin modificar código

---

## 📞 Contacto y Soporte

Si tienes problemas:

1. Verificar los logs de PostgreSQL
2. Verificar que las tablas existen
3. Ejecutar los queries de verificación
4. Revisar que el backend se reinició correctamente

**¡Listo para usar! 🚀**
