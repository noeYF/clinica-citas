# 🔍 Diagnóstico: Panel del Doctor - Citas Vacías

## 📋 Problema Reportado

El Panel del Doctor no muestra citas aunque existen en la base de datos.

---

## ✅ Código Revisado

He revisado todo el código y está **correctamente implementado**:

### **1. CitaRepository.java** ✅
```java
List<Cita> findByNumeroDocumentoDoctorAndFechaOrderByHoraAsc(String numeroDocumentoDoctor, LocalDate fecha);
```
- Método correcto según convenciones de Spring Data JPA
- Se generará: `WHERE numero_documento_doctor = ? AND fecha = ? ORDER BY hora ASC`

### **2. CitaService.java** ✅
```java
public List<Cita> obtenerCitasDelDoctorPorFecha(String numeroDocumentoDoctor, LocalDate fecha) {
    return citaRepository.findByNumeroDocumentoDoctorAndFechaOrderByHoraAsc(numeroDocumentoDoctor, fecha);
}
```
- Llama correctamente al repository

### **3. PanelDocController.java** ✅
```java
String numeroDocumentoDoctor = auth.getName();  // Obtiene DNI del doctor
LocalDate hoy = LocalDate.now();                 // Obtiene fecha actual
List<Cita> citasDelDia = citaService.obtenerCitasDelDoctorPorFecha(numeroDocumentoDoctor, hoy);
model.addAttribute("citas", citasDelDia);
```
- Obtiene el DNI correctamente desde Spring Security
- Usa LocalDate.now() correctamente
- Envía las citas al modelo con el nombre correcto

### **4. Modelo Cita.java** ✅
```java
@Column(name = "numero_documento_doctor", length = 12, nullable = false)
private String numeroDocumentoDoctor;

@Column(name = "fecha", nullable = false)
private LocalDate fecha;
```
- Las anotaciones @Column coinciden con los nombres de columna en BD

---

## 🧪 Pasos de Diagnóstico

### **Paso 1: Reinicia la aplicación y observa los logs**

Agregué logging detallado al controller. Cuando accedas a `/panelDoc`, verás en la consola:

```
====================================
🔍 PANEL DEL DOCTOR - DEBUG
DNI Doctor autenticado: 87654321
✅ Doctor encontrado: [Nombre] [Apellido]
📅 Fecha de hoy (LocalDate.now()): 2025-12-04
📋 Citas encontradas: 0
❌ No se encontraron citas para hoy
   Verificar en BD:
   SELECT * FROM cita WHERE numero_documento_doctor = '87654321' AND fecha = '2025-12-04';
====================================
```

**Además, verás la query SQL generada por Hibernate:**
```sql
Hibernate:
    select
        c1_0.id_cita,
        c1_0.estado,
        c1_0.fecha,
        c1_0.hora,
        c1_0.numero_documento_doctor,
        c1_0.numero_documento_paciente
    from
        cita c1_0
    where
        c1_0.numero_documento_doctor=?
        and c1_0.fecha=?
    order by
        c1_0.hora asc
```

### **Paso 2: Verifica que la query manual devuelva datos**

Ejecuta en pgAdmin:
```sql
SELECT * FROM cita
WHERE numero_documento_doctor = '87654321'
AND fecha = '2025-12-04';
```

**Si esta query devuelve datos**, el problema es una discrepancia entre Java LocalDate y PostgreSQL DATE.

**Si NO devuelve datos**, significa que:
- La fecha en BD no es '2025-12-04'
- O el DNI del doctor en BD no es exactamente '87654321'

### **Paso 3: Verifica los datos exactos en BD**

```sql
-- Ver todas las citas del doctor
SELECT id_cita, numero_documento_doctor, fecha, hora, estado
FROM cita
WHERE numero_documento_doctor LIKE '%87654321%'
ORDER BY fecha DESC;

-- Ver la fecha de hoy según PostgreSQL
SELECT CURRENT_DATE;

-- Ver si hay espacios en el DNI (muy común)
SELECT id_cita,
       LENGTH(numero_documento_doctor) as longitud_dni,
       numero_documento_doctor,
       fecha
FROM cita
WHERE numero_documento_doctor LIKE '%87654%';
```

---

## 🔧 Soluciones Según el Diagnóstico

### **Solución A: Problema de Zona Horaria**

Si LocalDate.now() en Java devuelve una fecha diferente a CURRENT_DATE en PostgreSQL:

**Actualiza application.properties:**
```properties
# Agregar al final
spring.jpa.properties.hibernate.jdbc.time_zone=America/Lima
```

### **Solución B: DNI con Espacios en Blanco**

Si el DNI en BD tiene espacios (ej: `'87654321 '` en lugar de `'87654321'`):

**Opción 1 - Limpiar BD:**
```sql
UPDATE cita SET numero_documento_doctor = TRIM(numero_documento_doctor);
UPDATE doctor SET numero_documento = TRIM(numero_documento);
UPDATE login SET numero_documento = TRIM(numero_documento);
```

**Opción 2 - Modificar el controller:**
```java
String numeroDocumentoDoctor = auth.getName().trim();
```

### **Solución C: Usar Query Personalizada (más robusta)**

Si Spring Data JPA está generando la query incorrectamente, usa una @Query personalizada.

**Actualiza CitaRepository.java:**
```java
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Integer> {

    // Método existente (Spring Data JPA)
    List<Cita> findByNumeroDocumentoDoctorAndFechaOrderByHoraAsc(String numeroDocumentoDoctor, LocalDate fecha);

    // Query personalizada alternativa (más explícita)
    @Query("SELECT c FROM Cita c " +
           "WHERE c.numeroDocumentoDoctor = :dniDoctor " +
           "AND c.fecha = :fecha " +
           "ORDER BY c.hora ASC")
    List<Cita> buscarCitasPorDoctorYFecha(@Param("dniDoctor") String dniDoctor,
                                           @Param("fecha") LocalDate fecha);
}
```

**Actualiza CitaService.java para usar la query alternativa:**
```java
public List<Cita> obtenerCitasDelDoctorPorFecha(String numeroDocumentoDoctor, LocalDate fecha) {
    // Intenta primero con el método de Spring Data JPA
    List<Cita> citas = citaRepository.findByNumeroDocumentoDoctorAndFechaOrderByHoraAsc(numeroDocumentoDoctor, fecha);

    // Si está vacío, intenta con la query personalizada
    if (citas == null || citas.isEmpty()) {
        System.out.println("⚠️ Método Spring Data devolvió vacío, intentando con @Query personalizada");
        citas = citaRepository.buscarCitasPorDoctorYFecha(numeroDocumentoDoctor, fecha);
    }

    return citas;
}
```

---

## 📊 Checklist de Verificación

Ejecuta estos pasos en orden:

### **1. Verificar datos en BD**
```sql
-- ¿Existe el doctor?
SELECT * FROM doctor WHERE numero_documento = '87654321';

-- ¿Hay citas para hoy?
SELECT * FROM cita WHERE fecha = CURRENT_DATE;

-- ¿Hay citas del doctor para hoy?
SELECT * FROM cita
WHERE numero_documento_doctor = '87654321'
AND fecha = CURRENT_DATE;

-- ¿Los DNIs tienen espacios?
SELECT id_cita,
       '|' || numero_documento_doctor || '|' as dni_con_pipes,
       LENGTH(numero_documento_doctor) as longitud
FROM cita;
```

### **2. Revisar logs de Spring Boot**

Al acceder a `/panelDoc`, revisa la consola y copia aquí:
- El mensaje que imprime el controller
- La query SQL que genera Hibernate
- Cualquier error o warning

### **3. Probar query manual**

Ejecuta la query que te sugiere el log del controller y verifica si devuelve datos.

### **4. Insertar datos de prueba**

Si no hay datos, inserta una cita de prueba:
```sql
INSERT INTO cita (numero_documento_paciente, numero_documento_doctor, fecha, hora, estado)
VALUES ('72875901', '87654321', CURRENT_DATE, '10:00:00', 'PENDIENTE');
```

---

## 🎯 Archivos Modificados

### **PanelDocController.java** (agregado logging)
```java
@GetMapping
public String mostrarPanel(Authentication auth, Model model) {
    String numeroDocumentoDoctor = auth.getName();

    System.out.println("====================================");
    System.out.println("🔍 PANEL DEL DOCTOR - DEBUG");
    System.out.println("DNI Doctor autenticado: " + numeroDocumentoDoctor);

    Doctor doctor = doctorRepository.findById(numeroDocumentoDoctor).orElse(null);

    if (doctor == null || doctor.getPersona() == null) {
        System.out.println("❌ Doctor NO encontrado en BD");
        System.out.println("====================================");
        return "redirect:/login";
    }

    System.out.println("✅ Doctor encontrado: " + doctor.getPersona().getNombre() + " " + doctor.getPersona().getApellido());

    String nombreCompleto = "Dr. " + doctor.getPersona().getNombre() + " " + doctor.getPersona().getApellido();
    model.addAttribute("nombreDoctor", nombreCompleto);

    LocalDate hoy = LocalDate.now();
    System.out.println("📅 Fecha de hoy (LocalDate.now()): " + hoy);

    List<Cita> citasDelDia = citaService.obtenerCitasDelDoctorPorFecha(numeroDocumentoDoctor, hoy);

    System.out.println("📋 Citas encontradas: " + (citasDelDia != null ? citasDelDia.size() : "null"));

    if (citasDelDia != null && !citasDelDia.isEmpty()) {
        System.out.println("✅ Mostrando " + citasDelDia.size() + " cita(s):");
        for (Cita cita : citasDelDia) {
            System.out.println("   - ID: " + cita.getIdCita() +
                             ", Paciente: " + cita.getNumeroDocumentoPaciente() +
                             ", Hora: " + cita.getHora() +
                             ", Estado: " + cita.getEstado());
        }
    } else {
        System.out.println("❌ No se encontraron citas para hoy");
        System.out.println("   Verificar en BD:");
        System.out.println("   SELECT * FROM cita WHERE numero_documento_doctor = '" + numeroDocumentoDoctor + "' AND fecha = '" + hoy + "';");
    }
    System.out.println("====================================");

    model.addAttribute("citas", citasDelDia);
    model.addAttribute("fechaHoy", hoy);

    return "panelDoc/index";
}
```

---

## 🚀 Instrucciones para Probar Ahora

### **1. Reinicia tu aplicación Spring Boot**
```bash
./mvnw spring-boot:run
```

### **2. Inicia sesión como doctor**
- URL: `http://localhost:8080/login`
- DNI: `87654321`
- Password: `doctor123`

### **3. Observa la consola de Spring Boot**

Copia y pégame TODO lo que aparezca en la consola, especialmente:
- El bloque que dice "🔍 PANEL DEL DOCTOR - DEBUG"
- La query SQL generada por Hibernate
- Cualquier error

### **4. Ejecuta la query que te sugiere el log**

El log te dirá exactamente qué query ejecutar en pgAdmin. Ejecútala y dime:
- ¿Devolvió filas?
- ¿Cuántas?
- ¿Qué valores tienen?

### **5. Verifica los datos en BD**

Ejecuta:
```sql
-- Ver TODAS las citas (sin filtros)
SELECT id_cita, numero_documento_doctor, fecha, hora, estado FROM cita;

-- Ver qué fecha es HOY en PostgreSQL
SELECT CURRENT_DATE;

-- Ver si LocalDate.now() coincide
SELECT CURRENT_DATE = '2025-12-04';  -- Cambia por la fecha que imprime el log
```

---

## 📞 Siguiente Paso

Una vez que ejecutes estos pasos, compárteme:

1. **Los logs de Spring Boot** (consola completa cuando accedes a `/panelDoc`)
2. **El resultado de las queries SQL** que te pedí
3. **Si la query manual devuelve datos** o no

Con esa información sabré exactamente cuál es el problema y te daré la solución específica.

---

**Fecha:** 04 de diciembre de 2025
**Estado:** 🔄 Diagnóstico en progreso - Esperando logs
