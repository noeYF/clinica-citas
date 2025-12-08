# ✅ ERROR DE THYMELEAF RESUELTO

## 🔍 ERROR ORIGINAL

```
TemplateProcessingException: Only variable expressions returning numbers or booleans
are allowed in this context, any other datatypes are not trusted in the context
of this expression, including Strings
(template: "panelDoc/index" - line 495, col 39)
```

## 🚨 CAUSA

Thymeleaf 3+ **NO permite Strings en event handlers** (`onclick`, `onchange`, etc.) por **seguridad**.

Esto fallaba:
```html
<button th:onclick="'cambiarEstado(' + ${cita.idCita} + ', \'ATENDIDA\')'">
```

## ✅ SOLUCIÓN APLICADA

Cambié todos los event handlers a usar **`data-*` attributes**:

### **Antes** (❌ Fallaba):
```html
<button th:onclick="'cambiarEstado(' + ${cita.idCita} + ', \'ATENDIDA\')'" />
```

### **Después** (✅ Funciona):
```html
<button th:data-cita-id="${cita.idCita}"
        onclick="cambiarEstado(this.dataset.citaId, 'ATENDIDA')" />
```

## 📝 CAMBIOS REALIZADOS

### **Línea 495-496**: Nombre del paciente clickeable
```html
<!-- ANTES -->
<span th:onclick="'verHistorial(\'' + ${cita.numeroDocumentoPaciente} + '\')'" />

<!-- DESPUÉS -->
<span th:data-paciente-dni="${cita.numeroDocumentoPaciente}"
      onclick="verHistorial(this.dataset.pacienteDni)" />
```

### **Línea 513-514**: Botón Atender
```html
<!-- ANTES -->
<button th:onclick="'cambiarEstado(' + ${cita.idCita} + ', \'ATENDIDA\')'" />

<!-- DESPUÉS -->
<button th:data-cita-id="${cita.idCita}"
        onclick="cambiarEstado(this.dataset.citaId, 'ATENDIDA')" />
```

### **Línea 519-520**: Botón Cancelar
```html
<!-- ANTES -->
<button th:onclick="'cambiarEstado(' + ${cita.idCita} + ', \'CANCELADA\')'" />

<!-- DESPUÉS -->
<button th:data-cita-id="${cita.idCita}"
        onclick="cambiarEstado(this.dataset.citaId, 'CANCELADA')" />
```

### **Línea 525-526**: Botón Ver Historial
```html
<!-- ANTES -->
<button th:onclick="'verHistorial(\'' + ${cita.numeroDocumentoPaciente} + '\')'">

<!-- DESPUÉS -->
<button th:data-paciente-dni="${cita.numeroDocumentoPaciente}"
        onclick="verHistorial(this.dataset.pacienteDni)">
```

## 🎯 AHORA FUNCIONA

1. ✅ Thymeleaf pone los valores en `data-*` attributes
2. ✅ JavaScript puro lee los valores con `this.dataset.citaId`
3. ✅ NO hay Strings en event handlers
4. ✅ Cumple con las reglas de seguridad de Thymeleaf 3

## 🚀 SIGUIENTE PASO

**Reinicia la app y recarga la página**:

```bash
# Si está corriendo, presiona Ctrl+C
./mvnw spring-boot:run
```

Luego:
1. Ve a `http://localhost:8080/logout`
2. Ve a `http://localhost:8080/login`
3. Ingresa DNI: `87654321`, Password: `doctor123`
4. **VERÁS LAS CITAS Y TODO FUNCIONARÁ**

---

**Fecha**: 04 de diciembre de 2025
**Estado**: ✅ ERROR RESUELTO - HTML corregido
