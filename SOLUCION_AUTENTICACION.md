# ✅ SOLUCIÓN - Problema de Autenticación ADMIN y DOCTOR

## 🔍 Diagnóstico Completado

**PROBLEMA IDENTIFICADO:**
Las contraseñas en la base de datos **SÍ están correctamente hasheadas con BCrypt**, pero las contraseñas que estás intentando usar (`Admin2025!` y `Doctor2025!`) **NO coinciden** con los hashes almacenados.

### Evidencia del Diagnóstico:

```json
{
  "password_match": false,
  "error_password": "La contraseña NO coincide",
  "hash_bd_length": 60,
  "hash_bd_starts_with_$2": true
}
```

Esto significa que:
- ✅ Los hashes son válidos (60 caracteres, formato BCrypt correcto)
- ✅ Los roles están correctos (ROLE_ADMIN, ROLE_DOCTOR)
- ✅ CustomUserDetailsService funciona correctamente
- ✅ SecurityConfig está bien configurado
- ❌ **Las contraseñas originales son desconocidas**

---

## 🎯 SOLUCIÓN: Actualizar las Contraseñas

Tienes 2 opciones según tus necesidades:

### **Opción A: Contraseñas Simples (Para Testing)**

**Archivo:** `fix_passwords.sql`

**Contraseñas:**
- ADMIN: `admin123`
- DOCTOR: `doctor123`

### **Opción B: Contraseñas Seguras (Recomendado)**

**Archivo:** `fix_passwords_secure.sql`

**Contraseñas:**
- ADMIN: `Admin2025!`
- DOCTOR: `Doctor2025!`

**Estos son los hashes que generó tu endpoint `/debug-auth`**, así que sabemos con certeza que funcionarán.

---

## 📝 Pasos para Aplicar la Solución

### **Paso 1: Elegir qué script ejecutar**

Para desarrollo/testing → usa `fix_passwords.sql` (contraseñas simples)
Para producción → usa `fix_passwords_secure.sql` (contraseñas seguras)

### **Paso 2: Ejecutar el script en PostgreSQL**

**Opción A: Desde pgAdmin**
1. Abre pgAdmin
2. Conéctate a tu base de datos `clinica_bd`
3. Click derecho en la base de datos → "Query Tool"
4. Abre el archivo SQL correspondiente
5. Click en el botón "Execute" (▶️)
6. Verifica que diga "UPDATE 4" (4 filas actualizadas)

**Opción B: Desde línea de comandos**
```bash
# Para contraseñas simples:
psql -U postgres -d clinica_bd -f fix_passwords.sql

# Para contraseñas seguras:
psql -U postgres -d clinica_bd -f fix_passwords_secure.sql
```

### **Paso 3: Verificar que se aplicaron los cambios**

Ejecuta esta query en PostgreSQL:
```sql
SELECT
    numero_documento,
    id_rol,
    CASE
        WHEN id_rol = 1 THEN 'ADMIN'
        WHEN id_rol = 2 THEN 'DOCTOR'
        WHEN id_rol = 3 THEN 'PACIENTE'
    END as rol,
    LENGTH(contrasena) as hash_length,
    LEFT(contrasena, 10) as hash_prefix
FROM login
ORDER BY id_rol, numero_documento;
```

**Resultado esperado:**
```
 numero_documento | id_rol |   rol    | hash_length | hash_prefix
------------------+--------+----------+-------------+-------------
 12345678         |      1 | ADMIN    |          60 | $2a$10$N9q  (o $2a$10$bfJ)
 99999999         |      1 | ADMIN    |          60 | $2a$10$N9q  (o $2a$10$bfJ)
 87654321         |      2 | DOCTOR   |          60 | $2a$10$5VB  (o $2a$10$deV)
 88888888         |      2 | DOCTOR   |          60 | $2a$10$5VB  (o $2a$10$deV)
 72875901         |      3 | PACIENTE |          60 | $2a$10$...
```

### **Paso 4: NO necesitas reiniciar la aplicación**

Spring Boot carga las contraseñas desde la BD en cada intento de login, así que los cambios son **inmediatos**.

### **Paso 5: Probar el login**

#### **Si usaste fix_passwords.sql:**

**Login ADMIN:**
- DNI: `99999999`
- Password: `admin123`

**Login DOCTOR:**
- DNI: `87654321`
- Password: `doctor123`

#### **Si usaste fix_passwords_secure.sql:**

**Login ADMIN:**
- DNI: `99999999`
- Password: `Admin2025!`

**Login DOCTOR:**
- DNI: `87654321`
- Password: `Doctor2025!`

---

## 🧪 Verificación Final

### **Test 1: Verificar con /debug-auth**

**Para ADMIN (contraseña simple):**
```
http://localhost:8080/debug-auth?dni=99999999&password=admin123
```

**Resultado esperado:**
```json
{
  "password_match": true,
  "rol_nombre": "ROLE_ADMIN"
}
```

**Para DOCTOR (contraseña simple):**
```
http://localhost:8080/debug-auth?dni=87654321&password=doctor123
```

**Resultado esperado:**
```json
{
  "password_match": true,
  "rol_nombre": "ROLE_DOCTOR"
}
```

### **Test 2: Login desde el navegador**

1. Ve a `http://localhost:8080/login`
2. Ingresa DNI: `99999999`
3. Ingresa Password: `admin123` (o `Admin2025!` según el script que usaste)
4. Click "Ingresar"
5. **Resultado esperado:** Redirige a `/panelAdmin`

### **Test 3: Login Doctor**

1. Ve a `http://localhost:8080/login`
2. Ingresa DNI: `87654321`
3. Ingresa Password: `doctor123` (o `Doctor2025!` según el script que usaste)
4. Click "Ingresar"
5. **Resultado esperado:** Redirige a `/panelDoc`

### **Test 4: Ver logs de Spring Boot**

En la consola deberías ver:
```
====================================
🔍 CustomUserDetailsService - loadUserByUsername
DNI buscado: 99999999
✅ Usuario encontrado en BD
   - DNI: 99999999
   - ID Rol: 1
   - Password hash length: 60
   - Password starts with BCrypt: true
✅ Rol encontrado
   - ID Rol: 1
   - Nombre Rol: ROLE_ADMIN
✅ UserDetails creado correctamente
   - Username: 99999999
   - Authorities: [ROLE_ADMIN]
====================================
```

**SI ves esto y AÚN falla**, el problema está en la comparación de BCrypt, lo cual sería muy raro.

---

## 🔐 Después de Verificar que Funciona

Una vez que confirmes que ADMIN y DOCTOR pueden loguearse correctamente:

### **1. Eliminar endpoints de debug**

Opción A - Borrar el archivo completo:
```bash
rm src/main/java/com/clinica/clinica_citas/controller/DebugAuthController.java
```

Opción B - Comentar los métodos (más seguro):
Abre `DebugAuthController.java` y agrega `/* ... */` alrededor de todos los métodos.

### **2. Remover rutas públicas de debug**

Edita `SecurityConfig.java` línea 58:
```java
// ANTES:
.requestMatchers("/", "/login", "/register", "/forgot-password",
                 "/css/**", "/js/**", "/images/**",
                 "/debug-auth", "/hash-password", "/debug-usuarios").permitAll()

// DESPUÉS:
.requestMatchers("/", "/login", "/register", "/forgot-password",
                 "/css/**", "/js/**", "/images/**").permitAll()
```

### **3. Rehabilitar validación @Size en Login.java**

Edita `Login.java` línea 22:
```java
// ANTES:
// TEMPORALMENTE DESHABILITADO PARA DEBUGGING
// @Size(min = 60, max = 60, message = "La contraseña debe estar hasheada con BCrypt")

// DESPUÉS:
@Size(min = 60, max = 60, message = "La contraseña debe estar hasheada con BCrypt")
```

### **4. Remover logs de CustomUserDetailsService.java**

Opción A - Eliminar todos los `System.out.println()`:
```java
@Override
public UserDetails loadUserByUsername(String numeroDocumento) throws UsernameNotFoundException {
    Login login = loginRepository.findByNumeroDocumento(numeroDocumento);

    if (login == null) {
        throw new UsernameNotFoundException("Usuario no encontrado: " + numeroDocumento);
    }

    Rol rol = rolRepository.findById(login.getIdRol())
            .orElseThrow(() -> new UsernameNotFoundException("Rol no encontrado para el usuario"));

    return User.builder()
            .username(login.getNumeroDocumento())
            .password(login.getContrasena())
            .authorities(rol.getNombreRol())
            .build();
}
```

Opción B - Usar SLF4J Logger (mejor práctica):
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Override
    public UserDetails loadUserByUsername(String numeroDocumento) throws UsernameNotFoundException {
        log.debug("Cargando usuario: {}", numeroDocumento);
        // ... resto del código
    }
}
```

### **5. Borrar archivos SQL temporales (opcional)**

```bash
rm fix_passwords.sql
rm fix_passwords_secure.sql
rm DIAGNOSTICO_AUTENTICACION.md
rm SOLUCION_AUTENTICACION.md
```

---

## 📊 Resumen de Credenciales

### **Con fix_passwords.sql (SIMPLE):**

| Rol    | DNI      | Password   | Redirige a     |
|--------|----------|------------|----------------|
| ADMIN  | 99999999 | admin123   | /panelAdmin    |
| ADMIN  | 12345678 | admin123   | /panelAdmin    |
| DOCTOR | 87654321 | doctor123  | /panelDoc      |
| DOCTOR | 88888888 | doctor123  | /panelDoc      |

### **Con fix_passwords_secure.sql (SEGURO):**

| Rol    | DNI      | Password     | Redirige a     |
|--------|----------|--------------|----------------|
| ADMIN  | 99999999 | Admin2025!   | /panelAdmin    |
| ADMIN  | 12345678 | Admin2025!   | /panelAdmin    |
| DOCTOR | 87654321 | Doctor2025!  | /panelDoc      |
| DOCTOR | 88888888 | Doctor2025!  | /panelDoc      |

---

## 🎓 Explicación Técnica (Por qué funcionará)

### **Los hashes generados:**

Los hashes en `fix_passwords_secure.sql` son **exactamente los mismos** que generó tu endpoint `/debug-auth`:

```json
{
  "nuevo_hash_generado": "$2a$10$bfJScg5ereXY3JuXtGXRJ.uvrpRb98RXEvKx1yNHFAznZvpY7e5ki"
}
```

Este hash se generó usando:
```java
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
String hash = encoder.encode("Admin2025!");
```

Cuando hagas login con `Admin2025!`, Spring Security hará:
```java
boolean matches = encoder.matches("Admin2025!", "$2a$10$bfJScg5ereXY3JuXtGXRJ...");
// returns: true ✅
```

### **Flujo de Autenticación:**

1. Usuario ingresa DNI y password en `/login`
2. Spring Security llama a `CustomUserDetailsService.loadUserByUsername(dni)`
3. Se carga el usuario de BD con su hash
4. `DaoAuthenticationProvider` compara:
   ```java
   passwordEncoder.matches(passwordIngresada, hashEnBD)
   ```
5. Si coincide → autenticación exitosa
6. Se asignan las authorities (`ROLE_ADMIN`)
7. Se redirige según el rol (`/panelAdmin`)

---

## ✅ Checklist Final

- [ ] Elegí qué script SQL usar (simple o seguro)
- [ ] Ejecuté el script en PostgreSQL
- [ ] Verifiqué que se actualizaron 4 filas
- [ ] Probé login ADMIN con `/debug-auth` → `password_match: true`
- [ ] Probé login DOCTOR con `/debug-auth` → `password_match: true`
- [ ] Probé login ADMIN desde navegador → redirige a `/panelAdmin`
- [ ] Probé login DOCTOR desde navegador → redirige a `/panelDoc`
- [ ] Vi los logs de Spring Boot confirmando autenticación exitosa
- [ ] Eliminé/comenté `DebugAuthController.java`
- [ ] Removí rutas de debug de `SecurityConfig.java`
- [ ] Rehabilité validación `@Size` en `Login.java`
- [ ] Limpié logs de `CustomUserDetailsService.java`

---

## 🚨 Si Aún Falla Después de Esto

Si después de ejecutar el script SQL correcto **TODAVÍA** falla:

1. **Verifica que el script se ejecutó:**
   ```sql
   SELECT numero_documento, LEFT(contrasena, 20)
   FROM login
   WHERE numero_documento IN ('99999999', '87654321');
   ```

2. **Prueba con un usuario nuevo:**
   ```sql
   INSERT INTO persona (numero_documento, tipo_documento, nombre, apellido, celular, direccion, correo)
   VALUES ('11111111', 'DNI', 'Test', 'Admin', '999999999', 'Test', 'test@test.com');

   INSERT INTO login (numero_documento, contrasena, id_rol)
   VALUES ('11111111', '$2a$10$N9qo8uLOickgaeZ6.JO1Y.eVwYq8lCUbNhZFL2xY8DT6L0F8F4iMy', 1);
   ```
   Luego prueba login con DNI: `11111111` y password: `admin123`

3. **Verifica la conexión de la BD:**
   Asegúrate de que `application.properties` apunta a la BD correcta.

---

**¿Necesitas ayuda adicional?**

Después de ejecutar el script SQL, compárteme:
- El resultado del `SELECT` de verificación
- El resultado de `/debug-auth` con la nueva contraseña
- Los logs de Spring Boot al intentar login

**Fecha:** 04 de diciembre de 2025
**Estado:** ✅ Solución lista para aplicar
