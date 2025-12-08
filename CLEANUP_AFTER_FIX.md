# 🧹 Limpieza Post-Diagnóstico

Una vez que confirmes que ADMIN y DOCTOR pueden loguearse correctamente, ejecuta estos pasos para limpiar el código de debug.

---

## 📋 Archivos a Modificar

### **1. Eliminar DebugAuthController.java**

```bash
rm src/main/java/com/clinica/clinica_citas/controller/DebugAuthController.java
```

O si prefieres mantenerlo comentado para futuro debugging, ábrelo y comenta todo el contenido.

---

### **2. SecurityConfig.java - Remover rutas de debug**

**Archivo:** `src/main/java/com/clinica/clinica_citas/config/SecurityConfig.java`

**Línea 56-58, cambiar de:**
```java
.requestMatchers("/", "/login", "/register", "/forgot-password",
                 "/css/**", "/js/**", "/images/**",
                 "/debug-auth", "/hash-password", "/debug-usuarios").permitAll()
```

**A:**
```java
.requestMatchers("/", "/login", "/register", "/forgot-password",
                 "/css/**", "/js/**", "/images/**").permitAll()
```

---

### **3. Login.java - Rehabilitar validación @Size**

**Archivo:** `src/main/java/com/clinica/clinica_citas/model/Login.java`

**Líneas 21-22, cambiar de:**
```java
// TEMPORALMENTE DESHABILITADO PARA DEBUGGING
// @Size(min = 60, max = 60, message = "La contraseña debe estar hasheada con BCrypt")
```

**A:**
```java
@Size(min = 60, max = 60, message = "La contraseña debe estar hasheada con BCrypt")
```

---

### **4. CustomUserDetailsService.java - Limpiar logs**

**Archivo:** `src/main/java/com/clinica/clinica_citas/service/CustomUserDetailsService.java`

**Cambiar de:**
```java
@Override
public UserDetails loadUserByUsername(String numeroDocumento) throws UsernameNotFoundException {
    System.out.println("====================================");
    System.out.println("🔍 CustomUserDetailsService - loadUserByUsername");
    System.out.println("DNI buscado: " + numeroDocumento);

    Login login = loginRepository.findByNumeroDocumento(numeroDocumento);

    if (login == null) {
        System.out.println("❌ Usuario NO encontrado en BD");
        System.out.println("====================================");
        throw new UsernameNotFoundException("Usuario no encontrado: " + numeroDocumento);
    }

    System.out.println("✅ Usuario encontrado en BD");
    System.out.println("   - DNI: " + login.getNumeroDocumento());
    System.out.println("   - ID Rol: " + login.getIdRol());
    System.out.println("   - Password hash length: " + login.getContrasena().length());
    System.out.println("   - Password starts with BCrypt: " +
        (login.getContrasena().startsWith("$2a$") || login.getContrasena().startsWith("$2b$")));

    Rol rol = rolRepository.findById(login.getIdRol())
            .orElseThrow(() -> {
                System.out.println("❌ Rol NO encontrado para id_rol: " + login.getIdRol());
                System.out.println("====================================");
                return new UsernameNotFoundException("Rol no encontrado para el usuario");
            });

    System.out.println("✅ Rol encontrado");
    System.out.println("   - ID Rol: " + rol.getIdRol());
    System.out.println("   - Nombre Rol: " + rol.getNombreRol());

    UserDetails userDetails = User.builder()
            .username(login.getNumeroDocumento())
            .password(login.getContrasena())
            .authorities(rol.getNombreRol())
            .build();

    System.out.println("✅ UserDetails creado correctamente");
    System.out.println("   - Username: " + userDetails.getUsername());
    System.out.println("   - Authorities: " + userDetails.getAuthorities());
    System.out.println("====================================");

    return userDetails;
}
```

**A:**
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

---

## 🗑️ Archivos Temporales a Eliminar (Opcional)

```bash
rm fix_passwords.sql
rm fix_passwords_secure.sql
rm DIAGNOSTICO_AUTENTICACION.md
rm SOLUCION_AUTENTICACION.md
rm CLEANUP_AFTER_FIX.md
```

---

## 🔄 Después de los Cambios

1. **NO necesitas reiniciar** la aplicación para la mayoría de estos cambios
2. Si eliminaste `DebugAuthController.java`, entonces **SÍ reinicia** la aplicación
3. Verifica que los endpoints de debug ya no funcionen:
   - `http://localhost:8080/debug-usuarios` → Debe dar 403 o 404
   - `http://localhost:8080/debug-auth` → Debe dar 403 o 404

---

## ✅ Checklist de Limpieza

- [ ] Eliminado o comentado `DebugAuthController.java`
- [ ] Removidas rutas de debug de `SecurityConfig.java`
- [ ] Rehabilitada validación `@Size` en `Login.java`
- [ ] Limpiados logs de `CustomUserDetailsService.java`
- [ ] Eliminados archivos SQL temporales
- [ ] Reiniciada aplicación (si fue necesario)
- [ ] Verificado que endpoints de debug no funcionan
- [ ] Login ADMIN sigue funcionando
- [ ] Login DOCTOR sigue funcionando

---

**Fecha:** 04 de diciembre de 2025
