# Configuración de MercadoPago con Ngrok

## Problema Resuelto

Se corrigió el error 500 en `/pago/efectivo/generar` con las siguientes mejoras:

### 1. **Logging Detallado**
- ✅ Se agregaron logs completos en `MercadoPagoService` y `PagoController`
- ✅ Los logs muestran:
  - ID de cita y monto
  - Access Token (primeros 20 caracteres para seguridad)
  - Cada paso del proceso de creación de preferencia
  - Detalles completos de errores de MercadoPago API

### 2. **Configuración de Métodos de Pago**
- ✅ **ANTES**: Se excluían tarjetas (credit_card, debit_card, prepaid_card)
- ✅ **AHORA**: MercadoPago detecta automáticamente PagoEfectivo para Perú según la moneda (PEN)
- ✅ Esto evita errores de API por restricciones incorrectas

### 3. **URLs Dinámicas para Ngrok**
- ✅ El servicio lee la variable de entorno `NGROK_URL`
- ✅ Si no existe, usa `http://localhost:8080` por defecto
- ✅ Permite cambiar la URL pública sin modificar código

## Configuración de Ngrok

### Paso 1: Iniciar Ngrok
```bash
ngrok http 8080
```

Verás algo como:
```
Forwarding  https://abcd-1234-5678.ngrok-free.app -> http://localhost:8080
```

### Paso 2: Configurar Variable de Entorno

**En Windows (CMD):**
```cmd
set NGROK_URL=https://abcd-1234-5678.ngrok-free.app
./mvnw spring-boot:run
```

**En Windows (PowerShell):**
```powershell
$env:NGROK_URL="https://abcd-1234-5678.ngrok-free.app"
./mvnw spring-boot:run
```

**En Linux/Mac:**
```bash
export NGROK_URL=https://abcd-1234-5678.ngrok-free.app
./mvnw spring-boot:run
```

### Paso 3: Configurar Webhook en MercadoPago

1. Ir a https://www.mercadopago.com.pe/developers/panel/app
2. Seleccionar tu aplicación
3. En "Webhooks" agregar:
   ```
   https://TU-SUBDOMINIO.ngrok-free.app/webhook/mercadopago
   ```
4. Seleccionar eventos: `payment`

## Flujo Corregido de PagoEfectivo

### 1. Paciente Reserva Cita
```
POST /reservar-cita
→ Crea cita en BD con estado PENDIENTE
→ Redirige a /pago/seleccionar/{idCita}
```

### 2. Selecciona PagoEfectivo
```
GET /pago/efectivo/{idCita}
→ Muestra página con botón "Generar Código de Pago"
```

### 3. Genera Ticket
```javascript
POST /pago/efectivo/generar
Request: { idCita: 13, monto: "40.00" }

BACKEND:
→ MercadoPagoService.generarTicketPagoEfectivo()
→ Configura SDK con access token
→ Crea PreferenceRequest:
  - Item: "Pago de cita médica #13", S/ 40.00, PEN
  - Payment methods: installments = 1 (sin exclusiones)
  - Webhook URL: https://TU-NGROK.app/webhook/mercadopago
→ Llama a MercadoPago API: PreferenceClient.create()
→ Guarda pago en BD:
  - estado_pago = "PENDIENTE"
  - transaction_id = preference.getId()
  - ticket_url = preference.getSandboxInitPoint()
  - fecha_limite = hoy + 3 días
→ Retorna JSON al frontend:
  {
    "preferenceId": "123456789-abc...",
    "ticketUrl": "https://sandbox.mercadopago.com.pe/checkout/v1/redirect?pref_id=...",
    "fechaLimite": "2025-12-08"
  }
```

### 4. Frontend Muestra Ticket
```html
<!-- pago-efectivo.html -->
<a href="{{ticketUrl}}" target="_blank">📄 Ver Ticket de Pago</a>
<p>Válido hasta: {{fechaLimite}}</p>
```

### 5. Usuario Paga en Agente
```
Cliente → Abre ticketUrl → Ve código de pago
Cliente → Va a agente autorizado (BCP, Kasnet, Western Union, etc.)
Cliente → Paga con el código
Agente → Confirma pago
MercadoPago → Envía webhook a tu backend
```

### 6. Webhook Actualiza Estado
```
POST /webhook/mercadopago
Request: { type: "payment", data: { id: 789 } }

BACKEND:
→ WebhookController.recibirNotificacionMercadoPago()
→ MercadoPagoService.procesarNotificacionPago(789)
→ Consulta Payment en MercadoPago API
→ Obtiene external_reference = "CITA-13"
→ Busca pago en BD por external_reference
→ Actualiza estado según payment.status:
  - "approved" → estado_pago = "PAGADO"
  - "rejected"/"cancelled" → estado_pago = "RECHAZADO"
  - "pending"/"in_process" → estado_pago = "PENDIENTE"
→ Guarda cambios en BD
```

## Logs para Debugging

Cuando generes un ticket, verás en consola:

```
========================================
🟦 INICIANDO GENERACIÓN DE TICKET MERCADOPAGO
   ID Cita: 13
   Monto: S/ 40.00
   Access Token (primeros 20 chars): APP_USR-4247725889...
✅ Access Token configurado en MercadoPagoConfig
✅ No existe pago previo para esta cita
✅ Item creado: Pago de cita médica #13 - S/ 40.00
✅ Métodos de pago configurados
✅ URLs de retorno configuradas con base: https://tu-ngrok.app
✅ Webhook URL: https://tu-ngrok.app/webhook/mercadopago
📤 Enviando solicitud a MercadoPago API...
✅ Preferencia creada exitosamente
   Preference ID: 123456789-abc...
   Init Point: https://www.mercadopago.com.pe/checkout/v1/redirect?pref_id=...
   Sandbox Init Point: https://sandbox.mercadopago.com.pe/checkout/v1/redirect?pref_id=...
✅ Pago guardado en BD con estado PENDIENTE
✅ Respuesta preparada para frontend
========================================
```

**Si hay error**, verás:
```
🔴 ERROR MPApiException:
   Status Code: 401
   Message: Unauthorized
   API Response: {"message":"Invalid access token","status":401}
========================================
```

## Verificación del Flujo

### 1. Verificar Access Token
```bash
# En application.properties
mercadopago.access-token=APP_USR-4247725889697036-120500-e797bbe46f6aba98aa99d4f6271c9ebe-3041575792

# Debe empezar con "APP_USR-" para modo test
```

### 2. Verificar Ngrok
```bash
# Debe estar corriendo
ngrok http 8080

# Copiar URL pública y setear variable de entorno
set NGROK_URL=https://TU-URL.ngrok-free.app
```

### 3. Probar Endpoint Directamente
```bash
curl -X POST https://TU-NGROK.app/pago/efectivo/generar \
  -H "Content-Type: application/json" \
  -d '{"idCita": 13, "monto": "40.00"}'
```

Respuesta esperada:
```json
{
  "preferenceId": "123456789-abc...",
  "ticketUrl": "https://sandbox.mercadopago.com.pe/checkout/v1/redirect?pref_id=...",
  "fechaLimite": "2025-12-08"
}
```

### 4. Verificar Webhook en MercadoPago Dashboard
```
1. Ir a: https://www.mercadopago.com.pe/developers/panel/notifications/webhooks
2. Verificar que el webhook esté configurado
3. Probar enviando un evento de prueba
```

## Solución a Errores Comunes

### Error: "Api error. Check response for details"

**Causa**: Access token inválido o expirado

**Solución**:
1. Verificar en application.properties que el token sea correcto
2. Generar nuevo token de prueba en MercadoPago Dashboard
3. Verificar que el token empiece con `APP_USR-`

### Error: "Invalid payment_methods configuration"

**Causa**: Exclusión de métodos de pago incompatible con el país

**Solución**: ✅ Ya corregido - ahora NO excluimos tipos de pago

### Error: Webhook no llega

**Causa**: URL de ngrok no está configurada o expiró

**Solución**:
1. Reiniciar ngrok si la URL cambió
2. Actualizar variable de entorno `NGROK_URL`
3. Reiniciar Spring Boot
4. Actualizar webhook en MercadoPago Dashboard

## Archivos Modificados

1. ✅ `MercadoPagoService.java` - Logs detallados, sin exclusión de payment types
2. ✅ `PagoController.java` - Mejor manejo de errores y logging
3. ✅ `application.properties` - Ya tiene access token configurado

## Próximos Pasos

1. **Ejecutar aplicación con ngrok**:
   ```bash
   # Terminal 1
   ngrok http 8080

   # Terminal 2
   set NGROK_URL=https://TU-URL.ngrok-free.app
   ./mvnw spring-boot:run
   ```

2. **Probar flujo completo**:
   - Login como paciente
   - Reservar cita
   - Seleccionar PagoEfectivo
   - Generar ticket
   - Ver logs en consola

3. **Verificar logs**:
   - Debe mostrar "✅ Preferencia creada exitosamente"
   - Debe retornar ticketUrl al frontend
   - Frontend debe mostrar link "Ver Ticket de Pago"

4. **Probar pago** (opcional):
   - Abrir ticketUrl
   - Usar tarjeta de prueba de MercadoPago
   - Verificar que webhook actualice estado a PAGADO
