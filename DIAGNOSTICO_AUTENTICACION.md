# 🔍 Diagnóstico de Autenticación - ADMIN y DOCTOR

## 📋 Problema Reportado

Los usuarios con roles ADMIN y DOCTOR no pueden iniciar sesión. Spring Security muestra error de credenciales inválidas, pero:
- ✅ Los usuarios existen en la BD
- ✅ Los roles están correctos (1=ADMIN, 2=DOCTOR, 3=PACIENTE)
- ✅ El usuario PACIENTE sí puede loguearse correctamente

---

## 🎯 Causas Posibles Identificadas

### 1. **Contraseñas No Hasheadas con BCrypt**
Las contraseñas de ADMIN y DOCTOR pueden estar en texto plano o con otro tipo de hash.

### 2. **Hash Corrupto o Incompleto**
El hash puede no tener exactamente 60 caracteres o no empezar con `$2a$` o `$2b$`.

### 3. **Validación @Size Bloqueando**
La validación `@Size(min=60, max=60)` en Login.java estaba rechazando contraseñas que no tengan exactamente 60 caracteres.

### 4. **Problemas con el Rol**
El rol puede no estar correctamente cargado desde la BD o el nombre no tiene el prefijo `ROLE_`.

---

## 🛠️ Cambios Realizados para Diagnóstico

### 1. **Creado DebugAuthController.java**
Controlador temporal con 3 endpoints de diagnóstico:

- **GET /debug-usuarios** - Lista todos los usuarios y verifica sus hashes
- **GET /debug-auth?dni=XXX&password=YYY** - Prueba autenticación de un usuario específico
- **GET /hash-password?password=XXX** - Genera hash BCrypt para actualizar BD

### 2. **Deshabilitado @Size Validation en Login.java**
Temporalmente comentada la validación:
```java
// @Size(min = 60, max = 60, message = "La contraseña debe estar hasheada con BCrypt")
```

### 3. **Agregado Logging Detallado en CustomUserDetailsService**
Ahora imprime en consola:
- ✅ Si el usuario existe
- ✅ ID del rol y nombre del rol
- ✅ Longitud del hash
- ✅ Si el hash es BCrypt válido
- ✅ Authorities asignadas

### 4. **Endpoints de Debug Públicos en SecurityConfig**
Temporalmente permitidos sin autenticación:
```java
.requestMatchers("/debug-auth", "/hash-password", "/debug-usuarios").permitAll()
```

---

## 📝 Pasos para Diagnosticar

### **Paso 1: Reiniciar la Aplicación**

```bash
./mvnw spring-boot:run
```

O si usas IDE, reinicia la aplicación Spring Boot.

---

### **Paso 2: Verificar Todos los Usuarios**

Abre tu navegador y ve a:
```
http://localhost:8080/debug-usuarios
```

**Qué buscar:**
- ✅ Que `password_hash_length` sea **60** para todos
- ✅ Que `password_starts_with_bcrypt` sea **true** para todos
- ✅ Que `rol_nombre` sea `ROLE_ADMIN`, `ROLE_DOCTOR` o `ROLE_PACIENTE`

**Ejemplo de respuesta esperada:**
```json
{
  "total_usuarios": 3,
  "usuarios": {
    "99999999": {
      "dni": "99999999",
      "id_rol": 1,
      "password_hash_length": 60,
      "password_starts_with_bcrypt": true,
      "rol_nombre": "ROLE_ADMIN"
    },
    "87654321": {
      "dni": "87654321",
      "id_rol": 2,
      "password_hash_length": 60,
      "password_starts_with_bcrypt": true,
      "rol_nombre": "ROLE_DOCTOR"
    }
  }
}
```

---

### **Paso 3: Probar Usuario ADMIN**

Reemplaza `TU_PASSWORD` con la contraseña real del ADMIN:
```
http://localhost:8080/debug-auth?dni=99999999&password=TU_PASSWORD
```

**Qué buscar:**
- ✅ `usuario_existe` debe ser `true`
- ✅ `rol_nombre` debe ser `"ROLE_ADMIN"`
- ✅ `password_match` debe ser `true`
- ❌ Si `password_match` es `false`, la contraseña NO coincide

**Ejemplo de respuesta cuando TODO está bien:**
```json
{
  "usuario_existe": true,
  "dni": "99999999",
  "password_hash_bd": "$2a$10$abcd1234...",
  "id_rol": 1,
  "rol_nombre": "ROLE_ADMIN",
  "rol_id": 1,
  "password_ingresada": "admin123",
  "password_match": true,
  "hash_bd_length": 60,
  "hash_bd_starts_with_$2": true
}
```

**Ejemplo de respuesta cuando la contraseña NO coincide:**
```json
{
  "usuario_existe": true,
  "password_match": false,
  "error_password": "La contraseña NO coincide",
  "sugerencia": "Verifica que la contraseña en BD esté hasheada con BCrypt"
}
```

---

### **Paso 4: Probar Usuario DOCTOR**

Reemplaza `TU_PASSWORD` con la contraseña real del DOCTOR:
```
http://localhost:8080/debug-auth?dni=87654321&password=TU_PASSWORD
```

Revisa los mismos campos que en el Paso 3.

---

### **Paso 5: Revisar Logs de la Aplicación**

Intenta iniciar sesión con ADMIN o DOCTOR desde el formulario `/login`.

En la consola de tu IDE o terminal, deberías ver:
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

**Si ves esto y AÚN falla el login**, el problema está en la **comparación de contraseñas**.

---

## 🔧 Soluciones Según el Diagnóstico

### **Solución A: Contraseñas No Hasheadas**

Si `/debug-auth` muestra `password_match: false`, necesitas hashear las contraseñas.

#### 1. Genera hashes nuevos:

**Para ADMIN (password: admin123):**
```
http://localhost:8080/hash-password?password=admin123
```

**Para DOCTOR (password: doctor123):**
```
http://localhost:8080/hash-password?password=doctor123
```

Copia los hashes generados.

#### 2. Actualiza la BD:

Ejecuta estos SQLs en pgAdmin o tu cliente PostgreSQL:

```sql
-- Actualizar contraseña de ADMIN
UPDATE login
SET contrasena = '$2a$10$HASH_COPIADO_AQUI'
WHERE numero_documento = '99999999';

-- Actualizar contraseña de DOCTOR
UPDATE login
SET contrasena = '$2a$10$HASH_COPIADO_AQUI'
WHERE numero_documento = '87654321';

-- Verificar
SELECT numero_documento, LENGTH(contrasena), id_rol
FROM login;
```

#### 3. Reinicia la aplicación y prueba de nuevo.

---

### **Solución B: Hash Corrupto**

Si el hash NO empieza con `$2a$` o `$2b$`, está corrupto.

1. Genera nuevos hashes con `/hash-password`
2. Actualiza la BD con los nuevos hashes
3. Reinicia y prueba

---

### **Solución C: Rol Sin Prefijo ROLE_**

Si en `/debug-usuarios` ves que `rol_nombre` es solo `"ADMIN"` en lugar de `"ROLE_ADMIN"`:

Actualiza la tabla `rol` en PostgreSQL:
```sql
UPDATE rol SET nombre_rol = 'ROLE_ADMIN' WHERE id_rol = 1;
UPDATE rol SET nombre_rol = 'ROLE_DOCTOR' WHERE id_rol = 2;
UPDATE rol SET nombre_rol = 'ROLE_PACIENTE' WHERE id_rol = 3;

-- Verificar
SELECT * FROM rol;
```

---

### **Solución D: Problema con DaoAuthenticationProvider**

Si después de todo lo anterior TODAVÍA falla, el problema puede estar en cómo se comparan las contraseñas.

Verifica en SecurityConfig que `BCryptPasswordEncoder` esté correctamente inyectado:

```java
@Bean
public DaoAuthenticationProvider authenticationProvider() {
    DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
    authProvider.setUserDetailsService(customUserDetailsService);
    authProvider.setPasswordEncoder(passwordEncoder());  // ← Debe estar
    return authProvider;
}
```

---

## 🧪 Casos de Prueba

### **Test 1: Usuario PACIENTE (Control)**
- DNI: 88888888
- Debe loguearse correctamente
- Redirige a `/bienvenido`
- **Resultado esperado:** ✅ SUCCESS

### **Test 2: Usuario ADMIN**
- DNI: 99999999
- Password: (tu contraseña real)
- Debe loguearse correctamente
- Redirige a `/panelAdmin`
- **Resultado esperado:** ✅ SUCCESS

### **Test 3: Usuario DOCTOR**
- DNI: 87654321
- Password: (tu contraseña real)
- Debe loguearse correctamente
- Redirige a `/panelDoc`
- **Resultado esperado:** ✅ SUCCESS

---

## 📊 Checklist de Verificación

Marca cada item después de verificarlo:

- [ ] `/debug-usuarios` muestra todos los usuarios correctamente
- [ ] Todos los hashes tienen 60 caracteres
- [ ] Todos los hashes empiezan con `$2a$` o `$2b$`
- [ ] Todos los roles tienen prefijo `ROLE_`
- [ ] `/debug-auth` con ADMIN muestra `password_match: true`
- [ ] `/debug-auth` con DOCTOR muestra `password_match: true`
- [ ] Los logs muestran "✅ UserDetails creado correctamente"
- [ ] Login desde formulario funciona para ADMIN
- [ ] Login desde formulario funciona para DOCTOR
- [ ] ADMIN redirige a `/panelAdmin`
- [ ] DOCTOR redirige a `/panelDoc`

---

## 🚨 Errores Comunes y Soluciones

### Error: "Bad credentials"
**Causa:** Contraseña incorrecta o hash inválido
**Solución:** Usa `/debug-auth` para verificar `password_match`

### Error: "Usuario no encontrado"
**Causa:** El DNI no existe en tabla `login`
**Solución:** Verifica con `/debug-usuarios` que el usuario existe

### Error: "Rol no encontrado"
**Causa:** `id_rol` en tabla `login` no coincide con ningún `id_rol` en tabla `rol`
**Solución:** Verifica las FKs en la BD

### Error: "Access Denied"
**Causa:** El rol no tiene permisos para la ruta solicitada
**Solución:** Verifica que el rol tenga prefijo `ROLE_` y que SecurityConfig tenga `.hasRole("ADMIN")`

---

## 🔐 Recomendaciones de Seguridad

**⚠️ IMPORTANTE: Después de resolver el problema:**

1. **Eliminar endpoints de debug:**
   - Borra `DebugAuthController.java`
   - O comenta todos sus métodos

2. **Remover rutas públicas:**
   ```java
   // Eliminar de SecurityConfig:
   // "/debug-auth", "/hash-password", "/debug-usuarios"
   ```

3. **Rehabilitar validación @Size:**
   ```java
   @Size(min = 60, max = 60, message = "La contraseña debe estar hasheada con BCrypt")
   ```

4. **Remover logs de CustomUserDetailsService:**
   - Eliminar todos los `System.out.println()`
   - O usar logging con nivel DEBUG

5. **Cambiar contraseñas de prueba:**
   - Usa contraseñas seguras (min 12 caracteres, mayúsculas, números, símbolos)

---

## 📞 Si el Problema Persiste

Si después de seguir todos los pasos el problema continúa:

1. Comparte la salida completa de `/debug-usuarios`
2. Comparte la salida completa de `/debug-auth` para ADMIN
3. Comparte los logs de consola al intentar login
4. Comparte un `SELECT * FROM rol;` de tu BD
5. Comparte un `SELECT numero_documento, id_rol, LENGTH(contrasena) FROM login;`

---

## ✅ Resumen de Archivos Modificados

### Archivos Nuevos:
- `src/main/java/com/clinica/clinica_citas/controller/DebugAuthController.java`
- `DIAGNOSTICO_AUTENTICACION.md` (este archivo)

### Archivos Modificados:
- `src/main/java/com/clinica/clinica_citas/model/Login.java` - Deshabilitado @Size validation
- `src/main/java/com/clinica/clinica_citas/service/CustomUserDetailsService.java` - Agregado logging
- `src/main/java/com/clinica/clinica_citas/config/SecurityConfig.java` - Agregadas rutas públicas de debug

---

**Fecha:** 04 de diciembre de 2025
**Estado:** 🔄 Diagnóstico en progreso
**Siguiente paso:** Ejecutar `/debug-usuarios` y compartir resultados
