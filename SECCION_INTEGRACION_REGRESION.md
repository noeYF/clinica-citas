## 3.9 PRUEBAS DE INTEGRACIÓN

### Objetivo General

Validar que los módulos del sistema Clínica-Citas funcionan correctamente entre sí en flujos completos que dependen de varios componentes. Las pruebas de integración verifican la interacción entre controladores, servicios, repositorios, base de datos y APIs externas para asegurar que el sistema opera como un todo cohesivo.

### Módulos Involucrados

Las pruebas de integración cubren la interacción entre los siguientes módulos:

- ✅ **Módulo de Paciente** (registro, perfil, historial)
- ✅ **Módulo de Doctor** (gestión de citas, historial médico)
- ✅ **Módulo de Administrador** (gestión global)
- ✅ **Módulo de Citas** (creación, modificación, estados)
- ✅ **Módulo de Pagos** (Stripe, PagoEfectivo/MercadoPago, webhooks)
- ✅ **Historial del Paciente** (visualización de citas y pagos)
- ✅ **Historial del Doctor** (citas atendidas, pendientes, canceladas)
- ✅ **Base de Datos** (persistencia, integridad referencial, transacciones)

### Flujos de Integración Críticos

```
┌─────────────────────────────────────────────────────────────────┐
│              FLUJO COMPLETO: RESERVA DE CITA                    │
└─────────────────────────────────────────────────────────────────┘
                            ▼
    [Paciente] → [Especialidad] → [Doctor] → [Crear Cita]
                            ▼
              [Redirección a Pago] → [Stripe/MercadoPago]
                            ▼
            [Confirmación] → [Actualización BD] → [Historial]
```

---

### PI-001: Reservar Cita → Procesar Pago → Reflejar en Historial

**Objetivo:** Verificar el flujo completo desde la reserva de una cita hasta la visualización en el historial del paciente después de un pago exitoso.

**Módulos Integrados:**
- Módulo de Citas (creación)
- Módulo de Pagos (Stripe)
- Módulo de Historial del Paciente
- Base de Datos (transacciones)

| Paso | Módulo | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|--------|------------------|-------------------|
| 1 | Autenticación | Login como paciente | DNI: `12345678`<br>Password: `Password123` | Sesión activa, redirección a `/bienvenido` |
| 2 | Especialidades | Seleccionar especialidad | Click en "Cardiología" | Lista de doctores cargada |
| 3 | Selección Doctor | Seleccionar doctor | Click en "Dr. Juan Pérez" | Formulario de reserva visible |
| 4 | Creación de Cita | Ingresar fecha y hora | Fecha: `2025-12-15`<br>Hora: `10:00` | Cita creada en BD con estado PENDIENTE |
| 5 | Redirección Pago | Automática | - | Redirección a `/pago/seleccionar/{idCita}` |
| 6 | Selección Método | Click "Pagar con Tarjeta" | - | Formulario Stripe visible |
| 7 | Pago con Stripe | Ingresar tarjeta de prueba | Número: `4242 4242 4242 4242`<br>Fecha: `12/25`<br>CVC: `123` | PaymentIntent creado en Stripe |
| 8 | Confirmación Pago | Stripe confirma pago | - | Estado de pago actualizado a PAGADO |
| 9 | Actualización BD | Automática | - | Registro Pago creado:<br>• `id_cita`: ID de cita<br>• `monto`: 40.00<br>• `estado_pago`: PAGADO<br>• `transaction_id`: ID de Stripe |
| 10 | Verificación Historial | Ir a `/paciente/citas` | - | Cita visible en sección "Pendientes" |
| 11 | Verificación Detalles | Click en cita | - | Información completa:<br>• Doctor: Dr. Juan Pérez<br>• Fecha: 15/12/2025<br>• Hora: 10:00<br>• Estado: PENDIENTE<br>• Pago: PAGADO - S/ 40.00 |

**Consulta SQL de Verificación:**
```sql
-- Verificar que cita y pago están correctamente relacionados
SELECT
    c.id_cita,
    c.fecha,
    c.hora,
    c.estado AS estado_cita,
    c.numero_documento_paciente,
    p.id_pago,
    p.monto,
    p.estado_pago,
    p.metodo_pago,
    p.transaction_id
FROM cita c
LEFT JOIN pago p ON c.id_cita = p.id_cita
WHERE c.numero_documento_paciente = '12345678'
  AND c.fecha = '2025-12-15'
ORDER BY c.fecha DESC
LIMIT 1;
```

**Resultado Esperado de SQL:**
```
id_cita | fecha      | hora  | estado_cita | numero_documento_paciente | id_pago | monto | estado_pago | metodo_pago | transaction_id
--------|------------|-------|-------------|---------------------------|---------|-------|-------------|-------------|---------------
15      | 2025-12-15 | 10:00 | PENDIENTE   | 12345678                  | 23      | 40.00 | PAGADO      | STRIPE      | pi_1A2B3C...
```

**Criterios de Aceptación:**
- ✅ Cita creada con relación correcta a paciente y doctor
- ✅ Redirección automática al módulo de pago
- ✅ Pago procesado exitosamente por Stripe
- ✅ Registro de pago vinculado a cita (FK correcta)
- ✅ Estado de pago actualizado a PAGADO
- ✅ Transaction ID de Stripe almacenado
- ✅ Cita visible en historial del paciente
- ✅ Detalles completos accesibles desde historial
- ✅ Monto fijo de S/ 40.00 respetado
- ✅ Operación transaccional (COMMIT o ROLLBACK completo)

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

### PI-002: Doctor Modifica Cita → Paciente Visualiza Cambio

**Objetivo:** Verificar que las modificaciones realizadas por un doctor en una cita se reflejan correctamente en el historial del paciente en tiempo real.

**Módulos Integrados:**
- Módulo de Doctor (modificación de citas)
- Módulo de Historia Médica (creación/actualización)
- Módulo de Historial del Paciente (visualización)
- Base de Datos (actualización transaccional)

| Paso | Módulo | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|--------|------------------|-------------------|
| 1 | Autenticación Doctor | Login como doctor | DNI: `87654321`<br>Password: `Doctor123` | Sesión activa, panel doctor visible |
| 2 | Historial Doctor | Click "Historial de Citas" | - | Redirección a `/doctor/citas` |
| 3 | Selección Cita | Click "Modificar" en cita | ID cita: `15` | Formulario de modificación visible |
| 4 | Verificación Cita | Verificar datos originales | - | Fecha: `2025-12-15`<br>Hora: `10:00`<br>Diagnóstico: vacío |
| 5 | Modificación Fecha | Cambiar fecha | Nueva fecha: `2025-12-20` | Campo actualizado |
| 6 | Modificación Hora | Cambiar hora | Nueva hora: `14:00` | Campo actualizado |
| 7 | Agregar Diagnóstico | Ingresar diagnóstico médico | `Hipertensión arterial leve` | Mínimo 5 caracteres validado |
| 8 | Agregar Tratamiento | Ingresar tratamiento | `Enalapril 10mg, 1 vez al día por la mañana` | Campo opcional completado |
| 9 | Agregar Observaciones | Ingresar observaciones | `Control de presión arterial en 30 días` | Campo opcional completado |
| 10 | Guardar Cambios | Click "Guardar" | - | Datos guardados exitosamente |
| 11 | Verificar Mensaje | Ver confirmación | - | "Cita modificada exitosamente" |
| 12 | Autenticación Paciente | Logout doctor, login paciente | DNI: `12345678` | Sesión paciente activa |
| 13 | Historial Paciente | Ir a `/paciente/citas` | - | Lista de citas visible |
| 14 | Verificar Cambios | Click en cita modificada | ID: `15` | Detalles actualizados:<br>• Fecha: **20/12/2025**<br>• Hora: **14:00**<br>• Diagnóstico visible |
| 15 | Verificar Historia | Ver sección historia médica | - | Diagnóstico, tratamiento y observaciones visibles |

**Consulta SQL de Verificación:**
```sql
-- Verificar actualización de cita
SELECT
    c.id_cita,
    c.fecha,
    c.hora,
    c.estado,
    hm.id_historia,
    hm.diagnostico,
    hm.tratamiento,
    hm.observaciones,
    hm.fecha AS fecha_historia
FROM cita c
LEFT JOIN historiamedica hm
    ON c.numero_documento_paciente = hm.numero_documento_paciente
    AND c.numero_documento_doctor = hm.numero_documento_doctor
    AND c.fecha = hm.fecha
WHERE c.id_cita = 15;
```

**Resultado Esperado de SQL:**
```
id_cita | fecha      | hora  | estado    | id_historia | diagnostico                    | tratamiento                           | observaciones                         | fecha_historia
--------|------------|-------|-----------|-------------|--------------------------------|---------------------------------------|---------------------------------------|---------------
15      | 2025-12-20 | 14:00 | PENDIENTE | 8           | Hipertensión arterial leve     | Enalapril 10mg, 1 vez al día...       | Control de presión arterial en 30... | 2025-12-20
```

**Criterios de Aceptación:**
- ✅ Doctor puede modificar cita asignada a él
- ✅ Validación de propiedad (solo doctor propietario modifica)
- ✅ Fecha y hora actualizadas en tabla `cita`
- ✅ Historia médica creada o actualizada en tabla `historiamedica`
- ✅ Relaciones correctas (paciente + doctor + fecha)
- ✅ Validaciones de longitud aplicadas (diagnóstico ≥5 chars)
- ✅ Cambios visibles inmediatamente en historial del paciente
- ✅ No se pierde información de pago asociado
- ✅ Operación transaccional (@Transactional)
- ✅ Logs registrados correctamente

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

### PI-003: Cancelación de Cita → Reversión o Limpieza de Estado

**Objetivo:** Verificar que la cancelación de una cita actualiza correctamente los estados en base de datos y elimina la cita de las listas activas de doctores.

**Módulos Integrados:**
- Módulo de Paciente (cancelación)
- Módulo de Administrador (cancelación)
- Módulo de Historial del Doctor
- Base de Datos (actualización de estados)

| Paso | Módulo | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|--------|------------------|-------------------|
| 1 | Preparación | Verificar cita existente | Cita ID: `20`<br>Estado inicial: PENDIENTE<br>Paciente: `12345678`<br>Doctor: `87654321` | Cita confirmada en BD |
| 2 | Autenticación | Login como administrador | DNI: `11111111`<br>Password: `Admin123` | Panel admin visible |
| 3 | Gestión de Citas | Ir a `/panelAdmin/citas` | - | Lista de todas las citas |
| 4 | Buscar Cita | Filtrar por ID o paciente | ID: `20` | Cita visible en lista |
| 5 | Verificar Estado Inicial | Revisar estado | - | Badge azul "PENDIENTE" |
| 6 | Cancelar Cita | Click "Cancelar" | - | Modal de confirmación |
| 7 | Confirmar Cancelación | Click "Sí, cancelar" | - | Cita cancelada |
| 8 | Verificar Mensaje | Ver confirmación | - | "Cita cancelada exitosamente" |
| 9 | Verificar Lista Admin | Refrescar página | - | Badge rojo "CANCELADA" en cita 20 |
| 10 | Autenticación Doctor | Login como doctor | DNI: `87654321` | Panel doctor visible |
| 11 | Panel del Día | Verificar citas del día | Fecha: hoy | Cita 20 NO aparece (si era para hoy) |
| 12 | Historial Doctor | Ir a `/doctor/citas` | - | Página de historial completo |
| 13 | Sección Pendientes | Verificar sección pendientes | - | Cita 20 NO aparece en pendientes |
| 14 | Sección Canceladas | Verificar sección canceladas | - | Cita 20 SÍ aparece en canceladas |
| 15 | Autenticación Paciente | Login como paciente | DNI: `12345678` | Panel paciente visible |
| 16 | Historial Paciente | Ir a `/paciente/citas` | - | Historial completo |
| 17 | Verificar Canceladas | Ver sección canceladas | - | Cita 20 visible con estado CANCELADA |
| 18 | Verificar Estado Pago | Ver detalles de cita | - | Información de pago mantenida |

**Consulta SQL de Verificación:**
```sql
-- Verificar estado actualizado en BD
SELECT
    c.id_cita,
    c.fecha,
    c.hora,
    c.estado AS estado_cita,
    c.numero_documento_paciente,
    c.numero_documento_doctor,
    p.id_pago,
    p.estado_pago,
    p.monto
FROM cita c
LEFT JOIN pago p ON c.id_cita = p.id_cita
WHERE c.id_cita = 20;
```

**Resultado Esperado de SQL:**
```
id_cita | fecha      | hora  | estado_cita | numero_documento_paciente | numero_documento_doctor | id_pago | estado_pago | monto
--------|------------|-------|-------------|---------------------------|-------------------------|---------|-------------|-------
20      | 2025-12-18 | 09:00 | CANCELADA   | 12345678                  | 87654321                | 30      | PAGADO      | 40.00
```

**Criterios de Aceptación:**
- ✅ Estado de cita actualizado a CANCELADA en BD
- ✅ Cita eliminada de lista de pendientes del doctor
- ✅ Cita visible en sección "Canceladas" del doctor
- ✅ Cita visible en sección "Canceladas" del paciente
- ✅ Información de pago NO se elimina (mantiene historial)
- ✅ No aparece en panel del día del doctor
- ✅ Relaciones en BD mantenidas (no se eliminan registros)
- ✅ Solo cambio de estado (UPDATE, no DELETE)
- ✅ Mensaje de confirmación antes de cancelar
- ✅ Logs de operación registrados

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

### PI-004: Webhook de Pago → Actualización Automática → Notificación

**Objetivo:** Verificar que las notificaciones webhook de MercadoPago actualizan automáticamente el estado de los pagos y se reflejan en el historial del paciente.

**Módulos Integrados:**
- API Externa (MercadoPago webhook)
- Controlador de Webhook
- Módulo de Pagos (actualización de estado)
- Base de Datos (actualización)
- Logs del sistema

| Paso | Módulo | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|--------|------------------|-------------------|
| 1 | Preparación | Crear cita con pago pendiente | Pago en efectivo<br>Estado inicial: PENDIENTE | Pago ID: `35` con estado PENDIENTE |
| 2 | Simulación Webhook | Enviar POST a `/webhook/mercadopago` | ```json<br>{<br>  "type": "payment",<br>  "data": {<br>    "id": "123456789"<br>  }<br>}``` | Request recibido |
| 3 | Procesamiento | Controlador procesa notificación | - | Método webhook ejecutado |
| 4 | Consulta MercadoPago | Obtener detalles del pago | Payment ID: `123456789` | Pago confirmado como aprobado |
| 5 | Actualización BD | Actualizar estado | Estado: PAGADO | UPDATE ejecutado |
| 6 | Logs | Verificar registro en logs | - | "Pago 35 actualizado a PAGADO" |
| 7 | Verificación BD | Consultar tabla pago | ID: `35` | Estado actualizado en BD |
| 8 | Autenticación | Login como paciente | DNI del paciente asociado | Sesión activa |
| 9 | Historial | Ir a historial de citas | - | Lista visible |
| 10 | Verificar Estado | Click en cita asociada | - | Estado de pago: PAGADO |

**Consulta SQL de Verificación:**
```sql
-- Verificar actualización de webhook
SELECT
    p.id_pago,
    p.id_cita,
    p.monto,
    p.estado_pago,
    p.metodo_pago,
    p.cip_pagoefectivo,
    p.fecha_pago,
    c.estado AS estado_cita
FROM pago p
JOIN cita c ON p.id_cita = c.id_cita
WHERE p.id_pago = 35;
```

**Código de Webhook:**
```java
// MercadoPagoWebhookController.java
@PostMapping("/webhook/mercadopago")
public ResponseEntity<String> handleWebhook(@RequestBody Map<String, Object> payload) {
    System.out.println("📨 Webhook recibido: " + payload);

    String type = (String) payload.get("type");
    if ("payment".equals(type)) {
        Map<String, Object> data = (Map<String, Object>) payload.get("data");
        String paymentId = (String) data.get("id");

        // Actualizar estado del pago
        pagoService.updatePaymentFromWebhook(paymentId);
    }

    return ResponseEntity.ok("Webhook procesado");
}
```

**Criterios de Aceptación:**
- ✅ Endpoint `/webhook/mercadopago` accesible públicamente
- ✅ Notificación recibida y procesada correctamente
- ✅ Estado de pago actualizado automáticamente
- ✅ Logs de webhook registrados
- ✅ No requiere autenticación (webhook externo)
- ✅ Respuesta HTTP 200 OK enviada a MercadoPago
- ✅ Cambios visibles en historial del paciente
- ✅ Manejo de errores si pago no existe

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

### PI-005: Registro de Paciente → Login → Reserva de Cita (Flujo End-to-End)

**Objetivo:** Verificar el flujo completo de un usuario nuevo desde el registro hasta la reserva de su primera cita.

**Módulos Integrados:**
- Módulo de Autenticación (registro, login)
- Módulo de Paciente
- Módulo de Citas
- Base de Datos (creación de 3 entidades)

| Paso | Módulo | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|--------|------------------|-------------------|
| 1 | Registro | Ir a `/register` | - | Formulario visible |
| 2 | Registro | Completar formulario | DNI: `88776655`<br>Nombre: `Pedro`<br>Apellido: `González`<br>Celular: `987654321`<br>Correo: `pedro@mail.com`<br>Password: `Pedro123` | Validaciones pasadas |
| 3 | Registro | Click "Registrarse" | - | Redirección a `/login` con mensaje éxito |
| 4 | Verificación BD | Consultar tablas | - | 3 registros creados:<br>• persona<br>• login<br>• paciente |
| 5 | Login | Ingresar credenciales | DNI: `88776655`<br>Password: `Pedro123` | Login exitoso |
| 6 | Redirección | Automática | - | `/bienvenido` visible |
| 7 | Especialidades | Seleccionar especialidad | "Medicina General" | Lista de doctores |
| 8 | Doctor | Seleccionar doctor | Dr. Carlos Ramírez | Formulario de cita |
| 9 | Fecha/Hora | Ingresar datos | Fecha: `2025-12-25`<br>Hora: `11:00` | Validaciones pasadas |
| 10 | Crear Cita | Click "Reservar" | - | Cita creada exitosamente |
| 11 | Verificación | Historial de paciente | - | Cita visible como PENDIENTE |

**Consultas SQL de Verificación:**
```sql
-- 1. Verificar registro completo
SELECT
    p.numero_documento,
    p.nombre,
    p.apellido,
    p.correo,
    l.id_rol,
    pac.estado
FROM persona p
JOIN login l ON p.numero_documento = l.numero_documento
JOIN paciente pac ON p.numero_documento = pac.numero_documento
WHERE p.numero_documento = '88776655';

-- 2. Verificar cita creada
SELECT
    c.id_cita,
    c.fecha,
    c.hora,
    c.estado,
    c.numero_documento_paciente
FROM cita c
WHERE c.numero_documento_paciente = '88776655'
ORDER BY c.fecha DESC
LIMIT 1;
```

**Criterios de Aceptación:**
- ✅ Registro crea Persona, Login y Paciente en una transacción
- ✅ Contraseña hasheada con BCrypt (60 chars)
- ✅ Rol PACIENTE asignado automáticamente (id_rol = 3)
- ✅ Estado inicial "NUEVO"
- ✅ Login exitoso con credenciales nuevas
- ✅ Redirección correcta por rol
- ✅ Cita creada con relaciones correctas
- ✅ Flujo completo sin errores

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

## 3.10 PRUEBAS DE REGRESIÓN

### Objetivo General

Garantizar que nuevas funcionalidades (como el Historial del Doctor, mejoras en pagos, paneles, recuperación de contraseña u otros cambios recientes) no afecten ni rompan funciones previamente estables del sistema. Las pruebas de regresión se ejecutan después de cada ciclo de desarrollo para validar que las funcionalidades core siguen operando correctamente.

### Contexto de Cambios Recientes

El sistema ha experimentado las siguientes actualizaciones significativas:

1. ✅ **Historial Completo del Doctor** (`/doctor/citas`)
   - Nueva vista con 3 secciones (Pendientes, Atendidas, Canceladas)
   - Botón de acceso desde panel principal
   - Estadísticas por estado

2. ✅ **Recuperación de Contraseña**
   - Flujo completo con código de verificación por email
   - Integración con JavaMailSender
   - Validaciones de contraseña robustas (8+ chars, mayúscula, número)

3. ✅ **Modificación de Cuenta del Paciente**
   - Actualización de datos personales
   - Validaciones mejoradas

4. ✅ **Mejoras en Pagos**
   - Integración con Stripe mejorada
   - Simulador de PagoEfectivo

### Casos de Regresión

---

### PR-001: Validar Login Después de Añadir Historial del Doctor

**Objetivo:** Verificar que la funcionalidad de login no se vio afectada por los cambios recientes en el módulo del doctor.

**Cambios Relacionados:**
- Se agregó nueva ruta `/doctor/citas`
- Se modificó `DoctorCitasController`
- Se actualizó `panelDoc/index.html`

| Paso | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|------------------|-------------------|
| 1 | Navegar a `/login` | - | Formulario visible sin errores |
| 2 | Login como paciente | DNI: `12345678`<br>Password: `Password123` | Redirección a `/bienvenido` |
| 3 | Verificar sesión | - | Nombre visible, sesión activa |
| 4 | Logout | Click "Cerrar Sesión" | Redirección a `/login` |
| 5 | Login como doctor | DNI: `87654321`<br>Password: `Doctor123` | Redirección a `/panelDoc` |
| 6 | Verificar panel | - | Citas del día visibles |
| 7 | Verificar botón nuevo | - | Botón "Historial de Citas" visible |
| 8 | Logout | Click "Cerrar Sesión" | Sesión cerrada |
| 9 | Login como admin | DNI: `11111111`<br>Password: `Admin123` | Redirección a `/panelAdmin` |
| 10 | Verificar dashboard | - | 4 estadísticas visibles |
| 11 | Login con credenciales incorrectas | DNI: `12345678`<br>Password: `wrong` | Error: "Credenciales inválidas" |
| 12 | Verificar mensaje | - | Mensaje de error claro, formulario activo |

**Consulta SQL de Verificación:**
```sql
-- Verificar que tabla login no fue modificada
SELECT numero_documento, LENGTH(contrasena) as hash_length, id_rol
FROM login
WHERE numero_documento IN ('12345678', '87654321', '11111111');
```

**Resultado Esperado:**
```
numero_documento | hash_length | id_rol
-----------------|-------------|-------
12345678         | 60          | 3
87654321         | 60          | 2
11111111         | 60          | 1
```

**Criterios de Aceptación:**
- ✅ Login funciona para los 3 roles (Paciente, Doctor, Admin)
- ✅ Redirecciones correctas según rol
- ✅ Credenciales inválidas rechazadas
- ✅ Sesiones se crean correctamente
- ✅ Logout funciona sin errores
- ✅ No hay regresión en `SecurityConfig.java`
- ✅ BCrypt sigue funcionando (hash de 60 chars)

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

### PR-002: Validar Panel del Doctor Después de Nuevas Funciones

**Objetivo:** Verificar que el panel principal del doctor (`/panelDoc`) sigue mostrando correctamente las citas del día después de agregar el historial completo.

**Cambios Relacionados:**
- Se agregó método GET `/doctor/citas` en `DoctorCitasController`
- Se agregó botón "Historial de Citas" en `panelDoc/index.html`
- Se modificó import en controlador

| Paso | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|------------------|-------------------|
| 1 | Login como doctor | DNI: `87654321`<br>Password: `Doctor123` | Panel doctor visible |
| 2 | Verificar URL | - | URL: `/panelDoc` |
| 3 | Verificar título | - | "Panel del Doctor" visible |
| 4 | Verificar nombre | - | Nombre del doctor visible |
| 5 | Verificar sección citas | - | Título "Citas de Hoy" visible |
| 6 | Verificar lista | - | Solo citas de fecha actual |
| 7 | Verificar información | - | Cada cita muestra:<br>• Paciente<br>• Hora<br>• Estado<br>• Botones de acción |
| 8 | Verificar ordenamiento | - | Citas ordenadas por hora ascendente |
| 9 | Verificar botón "Atender" | Click en cita PENDIENTE | Estado cambia a ATENDIDA (AJAX) |
| 10 | Verificar botón "Historial" | Click en paciente | Modal con historial médico |
| 11 | Verificar botón nuevo | - | Botón "Historial de Citas" funcional |
| 12 | Click historial completo | - | Redirección a `/doctor/citas` |
| 13 | Volver al panel | Click "← Volver" | Regreso a `/panelDoc` |
| 14 | Verificar persistencia | - | Citas del día siguen visibles |

**Consulta SQL de Verificación:**
```sql
-- Verificar que solo se muestran citas del día del doctor autenticado
SELECT
    id_cita,
    fecha,
    hora,
    estado,
    numero_documento_doctor
FROM cita
WHERE numero_documento_doctor = '87654321'
  AND fecha = CURRENT_DATE
ORDER BY hora ASC;
```

**Criterios de Aceptación:**
- ✅ Panel del doctor carga sin errores
- ✅ Solo citas del día actual visibles
- ✅ Solo citas del doctor autenticado
- ✅ Información completa en cada tarjeta
- ✅ Botón "Atender" funciona (AJAX)
- ✅ Botón "Historial" funciona (modal)
- ✅ Botón "Historial de Citas" funciona (redirección)
- ✅ Navegación de regreso funciona
- ✅ No hay errores en consola del navegador
- ✅ No hay errores 500 en servidor

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

### PR-003: Regresión sobre Crear Cita

**Objetivo:** Verificar que la funcionalidad de creación de citas (paciente y administrador) sigue funcionando correctamente después de los cambios en módulos de pago.

**Cambios Relacionados:**
- Mejoras en integración con Stripe
- Simulador de PagoEfectivo actualizado
- Validaciones de monto agregadas

| Paso | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|------------------|-------------------|
| 1 | Login como paciente | DNI: `12345678` | Sesión activa |
| 2 | Seleccionar especialidad | "Pediatría" | Lista de doctores |
| 3 | Seleccionar doctor | Dra. María López | Formulario de cita |
| 4 | Ingresar fecha | `2025-12-30` | Fecha futura aceptada |
| 5 | Ingresar hora | `15:00` | Hora válida aceptada |
| 6 | Click "Reservar Cita" | - | Cita creada |
| 7 | Verificar redirección | - | `/pago/seleccionar/{idCita}` |
| 8 | Verificar estado en BD | - | Estado: PENDIENTE |
| 9 | Verificar relaciones | - | Paciente y doctor correctos |
| 10 | Logout paciente | - | Sesión cerrada |
| 11 | Login como admin | DNI: `11111111` | Panel admin |
| 12 | Ir a gestión de citas | `/panelAdmin/citas` | Lista de citas |
| 13 | Click "Crear Cita" | - | Modal visible |
| 14 | Seleccionar paciente | DNI: `12345678` | Paciente seleccionado |
| 15 | Seleccionar doctor | DNI: `87654321` | Doctor seleccionado |
| 16 | Ingresar fecha/hora | Fecha: `2025-12-28`<br>Hora: `10:00` | Datos válidos |
| 17 | Click "Guardar" | - | Cita creada |
| 18 | Verificar en lista | - | Nueva cita visible con estado PENDIENTE |

**Consultas SQL de Verificación:**
```sql
-- Verificar cita creada por paciente
SELECT
    id_cita,
    fecha,
    hora,
    estado,
    numero_documento_paciente,
    numero_documento_doctor
FROM cita
WHERE numero_documento_paciente = '12345678'
  AND fecha = '2025-12-30'
ORDER BY id_cita DESC
LIMIT 1;

-- Verificar cita creada por admin
SELECT
    id_cita,
    fecha,
    hora,
    estado,
    numero_documento_paciente,
    numero_documento_doctor
FROM cita
WHERE fecha = '2025-12-28'
  AND hora = '10:00'
ORDER BY id_cita DESC
LIMIT 1;
```

**Criterios de Aceptación:**
- ✅ Paciente puede crear cita desde frontend
- ✅ Redirección automática a pago funciona
- ✅ Admin puede crear cita desde panel
- ✅ Estado inicial PENDIENTE
- ✅ Relaciones correctas en BD
- ✅ Validaciones de fecha/hora funcionan
- ✅ No se permite fecha pasada
- ✅ Cita visible en historial del paciente
- ✅ Cita visible en historial del doctor
- ✅ No hay duplicados

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

### PR-004: Regresión sobre Pagos con Tarjeta (Stripe)

**Objetivo:** Verificar que el flujo de pago con tarjeta Stripe sigue funcionando correctamente después de actualizaciones en el módulo de pagos.

**Cambios Relacionados:**
- Mejoras en manejo de errores
- Validación de montos agregada
- Actualización de estados mejorada

| Paso | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|------------------|-------------------|
| 1 | Crear cita de prueba | - | Cita con estado PENDIENTE |
| 2 | Acceder a pago | `/pago/seleccionar/{idCita}` | Selección de método |
| 3 | Click "Pagar con Tarjeta" | - | Formulario Stripe visible |
| 4 | Verificar Stripe Elements | - | Elementos de Stripe cargados |
| 5 | Verificar monto | - | Monto fijo: S/ 40.00 |
| 6 | Ingresar tarjeta válida | `4242 4242 4242 4242` | Campo acepta entrada |
| 7 | Ingresar fecha | `12/25` | Validación pasada |
| 8 | Ingresar CVC | `123` | Validación pasada |
| 9 | Click "Pagar S/ 40.00" | - | Procesando |
| 10 | Esperar confirmación | - | Pago exitoso |
| 11 | Verificar redirección | - | `/pago/exito` |
| 12 | Verificar mensaje | - | "Pago procesado exitosamente" |
| 13 | Verificar en BD | - | Estado: PAGADO<br>Transaction ID guardado |
| 14 | Probar tarjeta rechazada | Tarjeta: `4000 0000 0000 0002` | Error: "Tarjeta rechazada" |
| 15 | Verificar estado | - | Estado: RECHAZADO en BD |

**Consulta SQL de Verificación:**
```sql
-- Verificar pago exitoso
SELECT
    p.id_pago,
    p.id_cita,
    p.monto,
    p.estado_pago,
    p.metodo_pago,
    p.transaction_id,
    LENGTH(p.transaction_id) AS id_length
FROM pago p
WHERE p.id_cita = [ID_CITA_PRUEBA]
  AND p.metodo_pago = 'STRIPE';
```

**Resultado Esperado:**
```
id_pago | id_cita | monto | estado_pago | metodo_pago | transaction_id | id_length
--------|---------|-------|-------------|-------------|----------------|----------
45      | 22      | 40.00 | PAGADO      | STRIPE      | pi_1A2B3C...   | 27
```

**Criterios de Aceptación:**
- ✅ Stripe Elements cargan correctamente
- ✅ Monto fijo de S/ 40.00 no modificable
- ✅ Tarjeta de prueba procesada exitosamente
- ✅ PaymentIntent creado en Stripe
- ✅ Estado actualizado a PAGADO
- ✅ Transaction ID almacenado
- ✅ Redirección a página de éxito
- ✅ Tarjetas rechazadas manejadas correctamente
- ✅ No se permite modificar monto desde cliente
- ✅ Logs de pago registrados

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

### PR-005: Regresión sobre Recuperación de Contraseña

**Objetivo:** Verificar que el flujo completo de recuperación de contraseña funciona correctamente después de la implementación inicial.

**Cambios Relacionados:**
- Implementación de `RecuperacionPasswordController`
- Integración con `EmailService`
- Creación de tabla `codigo_verificacion`
- Validaciones de contraseña robustas agregadas

| Paso | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|------------------|-------------------|
| 1 | Ir a `/login` | - | Formulario visible |
| 2 | Click "¿Olvidaste tu contraseña?" | - | Redirección a `/recuperar-password` |
| 3 | Ingresar correo | `paciente@mail.com` | Campo acepta email |
| 4 | Click "Enviar Código" | - | Código generado |
| 5 | Verificar email recibido | - | Email con código de 6 dígitos |
| 6 | Verificar BD | - | Código almacenado, usado=false |
| 7 | Ingresar código | Código recibido | Validación exitosa |
| 8 | Verificar redirección | - | `/recuperar-password/nueva-password` |
| 9 | Ingresar nueva contraseña | `NewPass123` | Validaciones: 8+ chars, mayúscula, número |
| 10 | Confirmar contraseña | `NewPass123` | Coincide |
| 11 | Click "Restablecer" | - | Contraseña actualizada |
| 12 | Verificar redirección | - | `/login` con mensaje éxito |
| 13 | Login con contraseña antigua | Password antigua | Error: credenciales inválidas |
| 14 | Login con contraseña nueva | `NewPass123` | Login exitoso |
| 15 | Verificar BD | - | Contraseña hasheada con BCrypt, código usado=true |

**Consultas SQL de Verificación:**
```sql
-- Verificar código de verificación
SELECT
    correo,
    codigo,
    usado,
    fecha_expiracion > NOW() AS vigente
FROM codigo_verificacion
WHERE correo = 'paciente@mail.com'
ORDER BY fecha_creacion DESC
LIMIT 1;

-- Verificar contraseña actualizada
SELECT
    numero_documento,
    LENGTH(contrasena) AS hash_length,
    SUBSTRING(contrasena, 1, 4) AS bcrypt_prefix
FROM login
WHERE numero_documento IN (
    SELECT numero_documento
    FROM persona
    WHERE correo = 'paciente@mail.com'
);
```

**Resultado Esperado:**
```
-- Código verificación
correo              | codigo   | usado | vigente
--------------------|----------|-------|--------
paciente@mail.com   | 705593   | true  | false

-- Contraseña
numero_documento | hash_length | bcrypt_prefix
-----------------|-------------|---------------
12345678         | 60          | $2a$
```

**Criterios de Aceptación:**
- ✅ Flujo completo funciona sin errores
- ✅ Email enviado correctamente
- ✅ Código generado de 6 dígitos
- ✅ Código expira en 10 minutos
- ✅ Código de un solo uso (usado=true después de validar)
- ✅ Validaciones de contraseña aplicadas (8+ chars, mayúscula, número)
- ✅ Contraseña actualizada con BCrypt
- ✅ Login funciona con nueva contraseña
- ✅ Login falla con contraseña antigua
- ✅ Código inválido rechazado

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

### PR-006: Regresión sobre Modificación de Cuenta del Paciente

**Objetivo:** Verificar que el paciente puede modificar sus datos personales correctamente después de actualizaciones en validaciones.

**Cambios Relacionados:**
- Mejoras en validaciones de formulario
- Actualización de controlador de cuenta

| Paso | Acción | Datos de Entrada | Resultado Esperado |
|------|--------|------------------|-------------------|
| 1 | Login como paciente | DNI: `12345678` | Sesión activa |
| 2 | Ir a modificar cuenta | `/paciente/cuenta/modificar` | Formulario pre-llenado |
| 3 | Verificar campos | - | Datos actuales visibles |
| 4 | Verificar DNI | - | Campo readonly (no editable) |
| 5 | Cambiar nombre | `Juan Carlos` | Validación de letras |
| 6 | Cambiar celular | `999888777` | Exactamente 9 dígitos |
| 7 | Cambiar correo | `nuevo@mail.com` | Validación de email |
| 8 | Cambiar grupo sanguíneo | `O+` | Opción válida |
| 9 | Click "Guardar Cambios" | - | Actualización procesada |
| 10 | Verificar mensaje | - | "Datos actualizados exitosamente" |
| 11 | Verificar BD | - | Cambios reflejados |
| 12 | Probar validaciones | Celular: `12345678` (8 dígitos) | Error: "9 dígitos requeridos" |
| 13 | Probar validaciones | Correo: `invalido` | Error: "Correo inválido" |

**Consulta SQL de Verificación:**
```sql
-- Verificar actualización
SELECT
    p.numero_documento,
    p.nombre,
    p.apellido,
    p.celular,
    p.correo,
    pac.grupo_sanguineo
FROM persona p
JOIN paciente pac ON p.numero_documento = pac.numero_documento
WHERE p.numero_documento = '12345678';
```

**Resultado Esperado:**
```
numero_documento | nombre       | apellido | celular   | correo          | grupo_sanguineo
-----------------|--------------|----------|-----------|-----------------|----------------
12345678         | Juan Carlos  | Ramírez  | 999888777 | nuevo@mail.com  | O+
```

**Criterios de Aceptación:**
- ✅ Formulario carga con datos actuales
- ✅ DNI no editable
- ✅ Campos se actualizan correctamente
- ✅ Validaciones de frontend funcionan
- ✅ Validaciones de backend funcionan
- ✅ Actualización transaccional (Persona + Paciente)
- ✅ Mensaje de éxito visible
- ✅ Cambios persistentes en BD
- ✅ Celular valida 9 dígitos
- ✅ Correo valida formato email

**Resultado Obtenido:** _[A completar durante ejecución]_

**Estado:** 🔲 No Ejecutado | ✅ Pasado | ❌ Fallido

**Observaciones:** _[Notas adicionales]_

---

## Resumen de Pruebas de Regresión

| ID | Caso de Regresión | Módulo Afectado | Prioridad | Estado |
|----|-------------------|----------------|-----------|--------|
| PR-001 | Login después de cambios en Doctor | Autenticación | CRÍTICA | 🔲 No Ejecutado |
| PR-002 | Panel Doctor después de historial | Panel Doctor | CRÍTICA | 🔲 No Ejecutado |
| PR-003 | Crear cita después de cambios en pagos | Citas | CRÍTICA | 🔲 No Ejecutado |
| PR-004 | Pagos Stripe después de mejoras | Pagos | CRÍTICA | 🔲 No Ejecutado |
| PR-005 | Recuperación de contraseña | Autenticación | ALTA | 🔲 No Ejecutado |
| PR-006 | Modificación de cuenta | Paciente | ALTA | 🔲 No Ejecutado |

**Total:** 6 casos de regresión (4 críticos, 2 alta prioridad)

---

**Fin de Secciones 3.9 y 3.10**
