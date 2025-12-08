# PagoEfectivo Simulado - Sistema de Pagos

## ✅ Cambios Implementados

Se ha **reemplazado completamente** el flujo real de MercadoPago por un sistema simulado de PagoEfectivo. Esto permite demostrar el prototipo sin necesidad de integración real con MercadoPago.

### 🎯 Características del Sistema Simulado

1. **✅ Genera CIP Falso Automático**
   - Formato: `CIP-PE-XXXXXX` (6 dígitos aleatorios)
   - Ejemplo: `CIP-PE-482918`, `CIP-PE-756234`
   - Cada simulación genera un CIP único

2. **✅ Crea Pagos Reales en la Base de Datos**
   - Inserta registros en la tabla `pago`
   - Asocia el pago con la cita (`id_cita`)
   - Estado: `PAGADO` (simulación exitosa) o `RECHAZADO` (simulación fallida)
   - Método de pago: `PagoEfectivo`
   - Guarda CIP generado en `transaction_id`

3. **✅ Dos Flujos de Simulación**
   - **Pago Exitoso**: Crea pago con estado `PAGADO`
   - **Pago Rechazado**: Crea pago con estado `RECHAZADO`

4. **✅ Diseño Coherente**
   - Los HTML mantienen el estilo visual del sistema
   - Colores, tipografía y diseño integrados
   - Badge de "SIMULACIÓN" para indicar que es un demo

---

## 🔧 Archivos Creados/Modificados

### Nuevos Archivos:

1. **[PagoEfectivoSimuladoService.java](src/main/java/com/clinica/clinica_citas/service/PagoEfectivoSimuladoService.java)**
   - Servicio para manejar simulaciones de pago
   - Métodos:
     - `generarCIPFalso()` - Genera código CIP aleatorio
     - `simularPagoExitoso()` - Crea pago con estado PAGADO
     - `simularPagoRechazado()` - Crea pago con estado RECHAZADO

2. **[pago-efectivo-simulado.html](src/main/resources/templates/pago/pago-efectivo-simulado.html)**
   - Página donde el usuario elige entre simular éxito o fallo
   - Dos botones: "Simular Pago Exitoso" y "Simular Pago Rechazado"

3. **[simulacion-pago-exitoso.html](src/main/resources/templates/pago/simulacion-pago-exitoso.html)**
   - Muestra confirmación de pago exitoso
   - Detalles: CIP, monto, fecha, estado PAGADO
   - Botón para volver al panel del paciente

4. **[simulacion-pago-fallido.html](src/main/resources/templates/pago/simulacion-pago-fallido.html)**
   - Muestra mensaje de pago rechazado
   - Detalles: CIP, monto, estado RECHAZADO
   - Botones: "Intentar Nuevamente" y "Ir al Panel"

### Archivos Modificados:

5. **[PagoController.java](src/main/java/com/clinica/clinica_citas/controller/PagoController.java)**
   - Nueva inyección: `PagoEfectivoSimuladoService`
   - Modificado `GET /pago/efectivo/{idCita}` → Ahora muestra `pago-efectivo-simulado.html`
   - Nuevas rutas:
     - `POST /pago/efectivo/simular-exito` → Simula pago exitoso
     - `POST /pago/efectivo/simular-fallo` → Simula pago rechazado

---

## 🚀 Flujo Completo

### 1. Paciente Reserva Cita
```
Usuario → Selecciona especialidad y doctor
       → Elige fecha y hora
       → Click "Proceder al Pago"
       → Sistema crea cita en BD
       → Redirige a /pago/seleccionar/{idCita}
```

### 2. Selección de Método de Pago
```
/pago/seleccionar/{idCita}
→ Muestra dos opciones:
  [💳 Tarjeta (Stripe - REAL)]
  [🏪 PagoEfectivo (SIMULADO)]
```

### 3. Click en PagoEfectivo
```
GET /pago/efectivo/{idCita}
→ Muestra: pago-efectivo-simulado.html
→ Badge: "🧪 MODO SIMULACIÓN"
→ Dos botones:
  [✅ Simular Pago Exitoso]
  [❌ Simular Pago Rechazado]
```

### 4A. Simular Pago Exitoso
```
POST /pago/efectivo/simular-exito
→ PagoEfectivoSimuladoService.simularPagoExitoso()
→ Genera CIP: CIP-PE-482918
→ Crea registro en tabla pago:
  {
    id_cita: 13,
    monto: 40.00,
    fecha: 2025-12-05,
    metodo_pago: "PagoEfectivo",
    estado_pago: "PAGADO",
    transaction_id: "CIP-PE-482918",
    external_reference: "SIMULADO-CITA-13"
  }
→ Redirige a: simulacion-pago-exitoso.html
→ Muestra:
  ✅ ¡Pago Exitoso!
  CIP: CIP-PE-482918
  Monto: S/ 40.00
  Estado: PAGADO ✓
  [Ir al Panel del Paciente]
```

### 4B. Simular Pago Rechazado
```
POST /pago/efectivo/simular-fallo
→ PagoEfectivoSimuladoService.simularPagoRechazado()
→ Genera CIP: CIP-PE-756234
→ Crea registro en tabla pago:
  {
    id_cita: 13,
    monto: 40.00,
    fecha: 2025-12-05,
    metodo_pago: "PagoEfectivo",
    estado_pago: "RECHAZADO",
    transaction_id: "CIP-PE-756234",
    external_reference: "SIMULADO-RECHAZADO-CITA-13"
  }
→ Redirige a: simulacion-pago-fallido.html
→ Muestra:
  ❌ Pago Rechazado
  CIP: CIP-PE-756234
  Monto: S/ 40.00
  Estado: RECHAZADO ✗
  [Intentar Nuevamente] [Ir al Panel]
```

---

## 📊 Comparación: Antes vs Ahora

### ❌ ANTES (MercadoPago Real)
```
GET /pago/efectivo/{idCita}
→ Mostraba: pago-efectivo.html
→ Botón "Generar Código de Pago"
→ POST /pago/efectivo/generar
→ Llamaba a MercadoPago API
→ Creaba Preference real
→ Requería ngrok + webhook
→ Dependía de access token válido
→ ERROR 500 si fallaba API
```

### ✅ AHORA (Simulado)
```
GET /pago/efectivo/{idCita}
→ Muestra: pago-efectivo-simulado.html
→ Dos botones de simulación
→ POST /pago/efectivo/simular-exito o simular-fallo
→ NO llama a MercadoPago API
→ Genera CIP falso internamente
→ NO requiere ngrok ni webhook
→ NO requiere access token
→ Siempre funciona (es simulado)
```

---

## 🧪 Testing del Sistema

### Probar Pago Exitoso:

1. Ejecutar aplicación:
   ```bash
   ./mvnw spring-boot:run
   ```

2. Abrir navegador: `http://localhost:8080`

3. Login como paciente (ejemplo: DNI de prueba)

4. Reservar cita:
   - Seleccionar especialidad
   - Seleccionar doctor
   - Elegir fecha y hora
   - Click "Proceder al Pago"

5. En página de selección, click "PagoEfectivo"

6. Click "Simular Pago Exitoso"

7. Verificar pantalla de éxito con CIP generado

8. Verificar en BD:
   ```sql
   SELECT * FROM pago WHERE id_cita = 13;
   ```
   Debe mostrar: `estado_pago = 'PAGADO'`

### Probar Pago Rechazado:

1-5. Mismos pasos anteriores

6. Click "Simular Pago Rechazado"

7. Verificar pantalla de rechazo con CIP generado

8. Verificar en BD:
   ```sql
   SELECT * FROM pago WHERE id_cita = 14;
   ```
   Debe mostrar: `estado_pago = 'RECHAZADO'`

---

## 📝 Logs del Sistema

### Simulación Exitosa:
```
========================================
🟢 SIMULANDO PAGO EXITOSO - PagoEfectivo
   ID Cita: 13
   Monto: S/ 40.00
   CIP Generado: CIP-PE-482918
✅ Pago simulado creado exitosamente en BD
   ID Pago: 45
   Estado: PAGADO
========================================
```

### Simulación Rechazada:
```
========================================
🔴 SIMULANDO PAGO RECHAZADO - PagoEfectivo
   ID Cita: 14
   Monto: S/ 40.00
   CIP Generado: CIP-PE-756234
❌ Pago simulado creado con estado RECHAZADO
   ID Pago: 46
   Estado: RECHAZADO
========================================
```

---

## ⚡ Ventajas del Sistema Simulado

1. **✅ No requiere credenciales de MercadoPago**
   - No necesita access token
   - No necesita configurar cuenta de prueba

2. **✅ No requiere ngrok**
   - Funciona completamente en localhost
   - No necesita exponer el backend públicamente

3. **✅ No depende de APIs externas**
   - Siempre funciona (no hay errores de API)
   - No hay límites de rate limiting

4. **✅ Perfecto para demostración**
   - Muestra el flujo completo
   - Permite probar ambos escenarios (éxito/fallo)
   - Crea registros reales en BD

5. **✅ Fácil de extender**
   - Si luego quieres integrar MercadoPago real, solo cambias el servicio
   - El resto del sistema sigue igual

---

## 🔄 Diferencias con Stripe

| Característica | Stripe (Tarjeta) | PagoEfectivo |
|---------------|------------------|--------------|
| **Integración** | Real | Simulada |
| **API Externa** | ✅ Sí (Stripe API) | ❌ No |
| **Credenciales** | Requeridas (pk_test, sk_test) | No requeridas |
| **Ngrok** | Opcional (para webhooks) | No necesario |
| **Pago Real** | Sí (modo test) | No (simulado) |
| **Registros en BD** | ✅ Sí | ✅ Sí |
| **Estados** | PENDIENTE → PAGADO/RECHAZADO | PAGADO o RECHAZADO (directo) |

---

## 🎨 Personalización

Si quieres modificar el generador de CIP:

```java
// En PagoEfectivoSimuladoService.java línea 18
public String generarCIPFalso() {
    Random random = new Random();
    int numeroAleatorio = 100000 + random.nextInt(900000);
    return "CIP-PE-" + numeroAleatorio;
}

// Puedes cambiar el formato, por ejemplo:
return "PE-" + numeroAleatorio;
// O agregar timestamp:
return "CIP-PE-" + System.currentTimeMillis();
```

---

## 📦 Resumen de Rutas

### Rutas Activas:

| Método | Ruta | Vista/Acción |
|--------|------|--------------|
| GET | `/pago/seleccionar/{idCita}` | Selección de método (Stripe o PagoEfectivo) |
| GET | `/pago/tarjeta/{idCita}` | Formulario Stripe (REAL) |
| POST | `/pago/tarjeta/crear-intent` | Crea PaymentIntent Stripe (REAL) |
| POST | `/pago/tarjeta/confirmar` | Confirma pago Stripe (REAL) |
| GET | `/pago/efectivo/{idCita}` | Simulador PagoEfectivo (SIMULADO) |
| POST | `/pago/efectivo/simular-exito` | Simula pago exitoso |
| POST | `/pago/efectivo/simular-fallo` | Simula pago rechazado |

### Rutas Obsoletas (Ya NO se usan):

| Método | Ruta | Estado |
|--------|------|--------|
| POST | `/pago/efectivo/generar` | ❌ Deshabilitada (usaba MercadoPago real) |
| GET | `/pago/efectivo/estado/{idCita}` | ⚠️ Opcional (aún existe pero no es necesaria) |

---

## 🚀 Próximos Pasos

El sistema está **100% funcional** con:
- ✅ Stripe para pagos con tarjeta (REAL)
- ✅ PagoEfectivo simulado (DEMO)
- ✅ Registros en base de datos
- ✅ Flujo completo paciente → reserva → pago → confirmación

**Para ejecutar:**
```bash
./mvnw spring-boot:run
```

**Para probar:**
1. Abrir: `http://localhost:8080`
2. Login como paciente
3. Reservar cita
4. Elegir "PagoEfectivo"
5. Simular pago (éxito o fallo)
6. Ver resultado en pantalla y verificar en BD
