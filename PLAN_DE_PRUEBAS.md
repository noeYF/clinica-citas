# PLAN DE PRUEBAS
## Sistema de Gestión de Citas Médicas - Clínica-Citas

---

**Proyecto:** Sistema Web de Gestión de Citas Médicas
**Versión del documento:** 1.0
**Fecha:** Diciembre 2025
**Equipo:** Acosta Ticona Yazid, Mateo Luis Keila, Mayta Orozco Carlos, Porras Palpa Jair

---

## ÍNDICE

1. [Visión General](#1-visión-general)
2. [Límites](#2-límites)
   - 2.1 [Alcance](#21-alcance)
   - 2.2 [Definiciones](#22-definiciones)
   - 2.3 [Configuración del equipo](#23-configuración-del-equipo)
3. [Riesgos de calidad](#3-riesgos-de-calidad)
4. [Calendario del plan de pruebas](#4-calendario-del-plan-de-pruebas)
5. [Transiciones](#5-transiciones)
   - 5.1 [Criterios de entrada](#51-criterios-de-entrada)
   - 5.2 [Criterios de salida](#52-criterios-de-salida)
6. [Configuración del ambiente de pruebas](#6-configuración-del-ambiente-de-pruebas)
7. [Pruebas al sistema desarrollado](#7-pruebas-al-sistema-desarrollado)
8. [Ejecución de pruebas](#8-ejecución-de-pruebas)
   - 8.1 [Participantes claves](#81-participantes-claves)
   - 8.2 [Seguimiento de casos de prueba y defectos/fallas](#82-seguimiento-de-casos-de-prueba-y-defectosfallas)
   - 8.3 [Gestión de liberación](#83-gestión-de-liberación)
   - 8.4 [Ciclo de pruebas](#84-ciclo-de-pruebas)
   - 8.5 [Horario o ventanas de pruebas](#85-horario-o-ventanas-de-pruebas)
9. [Riesgos y contingencias](#9-riesgos-y-contingencias)
10. [Historial de cambios del documento](#10-historial-de-cambios-del-documento)

---

## 1. VISIÓN GENERAL

El presente Plan de Pruebas tiene como objetivo establecer la estrategia, alcance y actividades de testing para el sistema **Clínica-Citas**, una aplicación web desarrollada con Spring Boot 3.5.6 para la gestión integral de citas médicas en un policlínico.

### Objetivos principales:

1. **Garantizar la funcionalidad completa** de todos los módulos críticos del sistema (autenticación, gestión de citas, pagos, perfiles de usuario).

2. **Validar la seguridad básica** del sistema, verificando protección contra vulnerabilidades comunes (SQL Injection, XSS, autenticación débil, manejo de sesiones).

3. **Validar los flujos de negocio** de los tres roles principales:
   - **Pacientes:** Registro, reserva de citas, pagos, visualización de historial
   - **Doctores:** Gestión de citas asignadas, modificación de estados, historial médico
   - **Administradores:** Gestión de usuarios, reportes, supervisión general

4. **Confirmar la estabilidad del sistema** antes del despliegue en producción, asegurando que no existan errores críticos que afecten la experiencia del usuario o la integridad de los datos.

5. **Verificar la integración correcta** con servicios externos (pasarelas de pago Stripe y MercadoPago, servicio de correo SMTP).

Este plan abarca pruebas funcionales, de integración y de seguridad básica, ejecutadas manualmente por el equipo de QA en ambiente de desarrollo local.

---

## 2. LÍMITES

### 2.1 Alcance

La siguiente tabla define qué aspectos del sistema están **incluidos** y **excluidos** del alcance de pruebas:

| **CATEGORÍA** | **INCLUIDO (SÍ)** | **EXCLUIDO (NO)** |
|--------------|-------------------|-------------------|
| **Autenticación y Seguridad** | ✅ Login por DNI<br>✅ Registro de pacientes<br>✅ Recuperación de contraseña con código de verificación<br>✅ Validación de roles (Admin, Doctor, Paciente)<br>✅ Protección de rutas por rol<br>✅ Pruebas básicas de SQL Injection y XSS | ❌ Autenticación OAuth2 / SSO<br>❌ Autenticación biométrica<br>❌ Auditoría avanzada de seguridad<br>❌ Pentesting profesional |
| **Gestión de Citas** | ✅ Reserva de cita por paciente<br>✅ Modificación de cita por doctor<br>✅ Cancelación de cita<br>✅ Visualización de historial completo (paciente y doctor)<br>✅ Validación de horarios disponibles<br>✅ Cambio de estado de cita (Pendiente, Atendida, Cancelada) | ❌ Reprogramación automática<br>❌ Notificaciones push en móvil<br>❌ Sincronización con calendarios externos (Google Calendar)<br>❌ Recordatorios automáticos por WhatsApp |
| **Gestión de Pagos** | ✅ Pago con tarjeta (Stripe)<br>✅ Pago en efectivo simulado (PagoEfectivo)<br>✅ Validación de montos<br>✅ Webhook de confirmación de pago<br>✅ Historial de pagos | ❌ Reembolsos automáticos<br>❌ Pagos parciales o cuotas<br>❌ Integración con billeteras digitales adicionales (Yape, Plin) |
| **Gestión de Usuarios** | ✅ Perfil de paciente (visualización y modificación)<br>✅ Perfil de doctor (visualización)<br>✅ Panel de administrador (visualización de pacientes y citas)<br>✅ Validación de datos personales (DNI, correo, celular) | ❌ Gestión avanzada de roles y permisos<br>❌ Importación masiva de usuarios<br>❌ Exportación de datos en formatos múltiples |
| **Base de Datos** | ✅ Inserción de registros (Persona, Login, Paciente, Cita, Pago)<br>✅ Actualización de registros<br>✅ Validación de integridad referencial<br>✅ Cascada de eliminación (Persona → Login → Paciente) | ❌ Pruebas de rendimiento con grandes volúmenes<br>❌ Backup y recuperación automática<br>❌ Optimización de consultas SQL |
| **Interfaz de Usuario** | ✅ Navegación entre pantallas<br>✅ Validación de campos en formularios<br>✅ Mensajes de error y éxito<br>✅ Diseño responsive básico | ❌ Pruebas de usabilidad avanzada<br>❌ Accesibilidad (WCAG 2.1)<br>❌ Compatibilidad con navegadores antiguos (IE11)<br>❌ Pruebas en dispositivos móviles nativos |
| **Tipos de Pruebas** | ✅ Pruebas funcionales manuales<br>✅ Pruebas de integración<br>✅ Pruebas de seguridad básicas<br>✅ Pruebas de regresión manual | ❌ Pruebas automatizadas (Selenium, JUnit)<br>❌ Pruebas de carga y estrés<br>❌ Pruebas de rendimiento<br>❌ Unit testing automático |

---

### 2.2 Definiciones

| **TÉRMINO** | **DEFINICIÓN** |
|------------|---------------|
| **Caso de Prueba (CP)** | Conjunto de condiciones, entradas y pasos de ejecución diseñados para verificar un requisito funcional o no funcional específico del sistema. Cada caso de prueba tiene un ID único (ej: CP-01, CP-02). |
| **Defecto / Falla** | Cualquier comportamiento del sistema que no cumple con los requisitos especificados o las expectativas del usuario. Clasificado por severidad (Crítica, Alta, Media, Baja). |
| **Severidad** | Nivel de impacto de un defecto en el funcionamiento del sistema:<br>• **Crítica:** Bloquea funcionalidad core (ej: no se puede hacer login, pagos fallan)<br>• **Alta:** Afecta funcionalidad importante pero existe workaround<br>• **Media:** Afecta funcionalidad secundaria<br>• **Baja:** Error estético o de UX sin impacto funcional |
| **Prueba de Regresión** | Re-ejecución de casos de prueba previamente exitosos para verificar que cambios recientes en el código no hayan introducido nuevos defectos en funcionalidades ya validadas. |
| **Prueba Funcional** | Verificación de que el sistema cumple con los requisitos funcionales especificados, validando entradas, procesamiento y salidas esperadas. |
| **Prueba de Integración** | Verificación de que los diferentes módulos/componentes del sistema funcionan correctamente cuando se combinan (ej: Cita + Pago + Notificación). |
| **Prueba de Seguridad** | Validación de mecanismos de protección del sistema contra ataques comunes (SQL Injection, XSS, CSRF, autenticación débil). |
| **Ambiente de Pruebas** | Configuración de hardware, software, red y datos utilizada para ejecutar las pruebas (servidor local, base de datos de desarrollo, navegadores). |
| **Criterio de Aceptación** | Condiciones que debe cumplir una funcionalidad para ser considerada completa y aceptable. Ejemplo: "El login debe redirigir correctamente según el rol del usuario". |
| **Sprint** | Período de desarrollo de 1-2 semanas en el que se implementan funcionalidades específicas. Al final de cada sprint se ejecutan pruebas. |
| **Build** | Versión compilada del sistema lista para ser desplegada y probada. |
| **Test Suite** | Conjunto organizado de casos de prueba que cubren un módulo o funcionalidad completa del sistema. |
| **Workaround** | Solución temporal o alternativa para evitar un defecto mientras se implementa la corrección definitiva. |

---

### 2.3 Configuración del equipo

| **NOMBRE** | **ROL PRINCIPAL** | **RESPONSABILIDADES EN PRUEBAS** | **DISPONIBILIDAD** |
|-----------|------------------|--------------------------------|-------------------|
| **Acosta Ticona Yazid** | QA Tester Lead | • Diseño de casos de prueba<br>• Ejecución de pruebas funcionales y de seguridad<br>• Documentación de defectos<br>• Coordinación de ciclos de prueba<br>• Reporte de resultados | 100% dedicado a QA |
| **Mateo Luis Keila** | QA Tester / Soporte | • Ejecución de casos de prueba<br>• Pruebas de regresión<br>• Validación de correcciones<br>• Soporte en documentación de evidencias<br>• Pruebas exploratorias | 100% dedicado a QA |
| **Mayta Orozco Carlos** | Developer Backend / QA Support | • Desarrollo y corrección de backend<br>• Soporte técnico para reproducción de defectos<br>• Ejecución de pruebas de integración<br>• Validación de queries SQL<br>• Unit testing manual | 30% dedicado a QA<br>70% desarrollo |
| **Porras Palpa Jair** | Developer FullStack / QA Support | • Desarrollo frontend y backend<br>• Soporte en corrección de defectos UI/UX<br>• Ejecución de pruebas de navegación<br>• Validación de responsive design<br>• Configuración de ambiente de pruebas | 30% dedicado a QA<br>70% desarrollo |

**Notas:**
- El equipo trabaja en modalidad colaborativa, con reuniones diarias de sincronización.
- Los desarrolladores participan activamente en la reproducción y corrección de defectos reportados por QA.
- La comunicación se realiza mediante WhatsApp, reuniones presenciales y documentación compartida en Google Drive.

---

## 3. RIESGOS DE CALIDAD

Los siguientes riesgos han sido identificados como potenciales amenazas a la calidad del sistema:

| **ID** | **RIESGO** | **PROBABILIDAD** | **IMPACTO** | **SEVERIDAD** | **MITIGACIÓN** |
|--------|-----------|-----------------|------------|--------------|---------------|
| **RQ-01** | **Pago duplicado:** Usuario hace doble clic en botón de pago y se genera cargo duplicado | Media | Alto | **ALTA** | • Deshabilitar botón de pago después del primer clic<br>• Validar en backend si ya existe pago para esa cita<br>• Implementar idempotencia en webhooks |
| **RQ-02** | **Cita duplicada:** Paciente reserva la misma cita múltiples veces por error del sistema | Media | Alto | **ALTA** | • Validar en backend si ya existe cita activa para ese paciente/doctor/horario<br>• Implementar constraint único en BD (fecha + hora + doctor)<br>• Bloquear horarios ya reservados en tiempo real |
| **RQ-03** | **Fallo de sesión:** Sesión expira inesperadamente o usuario puede acceder sin login | Baja | Crítico | **CRÍTICA** | • Configurar timeout de sesión adecuado (30 min)<br>• Validar sesión en cada request con Spring Security<br>• Implementar auto-logout después de inactividad<br>• Redirigir a login si sesión inválida |
| **RQ-04** | **Horarios inválidos:** Sistema permite reservar citas en horarios pasados o fuera del horario de atención | Media | Medio | **MEDIA** | • Validar en frontend y backend que fecha >= hoy<br>• Validar horarios permitidos (8:00-18:00)<br>• Validar días hábiles (lunes-viernes)<br>• Mostrar solo horarios disponibles |
| **RQ-05** | **Datos inconsistentes entre paciente/doctor:** Información de citas no se sincroniza correctamente entre vistas | Baja | Alto | **ALTA** | • Usar transacciones (@Transactional) en operaciones críticas<br>• Validar integridad referencial en BD<br>• Implementar refresh automático en vistas de historial |
| **RQ-06** | **Ataque SQL Injection:** Campos de entrada vulnerables a inyección SQL | Baja | Crítico | **CRÍTICA** | • Usar JPA/Hibernate con queries parametrizadas<br>• Validar y sanitizar todas las entradas<br>• Ejecutar pruebas de penetración básicas<br>• Usar PreparedStatements en queries nativos |
| **RQ-07** | **Ataque XSS (Cross-Site Scripting):** Scripts maliciosos ejecutados en formularios | Baja | Alto | **ALTA** | • Escapar HTML en Thymeleaf (th:text en lugar de th:utext)<br>• Validar entradas en backend con Apache Commons<br>• Implementar Content Security Policy headers |
| **RQ-08** | **Campos sin validar:** Formularios aceptan datos incorrectos (DNI con letras, correos inválidos, teléfonos incorrectos) | Alta | Medio | **MEDIA** | • Validar en frontend con HTML5 (pattern, type, maxlength)<br>• Validar en backend con regex y Apache Commons<br>• Mostrar mensajes de error claros al usuario |
| **RQ-09** | **Contraseñas débiles:** Sistema acepta contraseñas inseguras fáciles de adivinar | Media | Alto | **ALTA** | • Implementar validación: mínimo 8 caracteres, 1 mayúscula, 1 número<br>• Encriptar con BCrypt (ya implementado)<br>• Mostrar requisitos al usuario en tiempo real |
| **RQ-10** | **Fallo en envío de correo:** Código de recuperación de contraseña no llega al usuario | Media | Alto | **ALTA** | • Configurar correctamente SMTP con App Password de Gmail<br>• Implementar manejo de excepciones en EmailService<br>• Mostrar mensaje claro si el envío falla<br>• Verificar que el correo existe antes de enviar código |
| **RQ-11** | **Webhook de pago no procesado:** Stripe/MercadoPago envía confirmación pero no se actualiza el estado en BD | Baja | Crítico | **CRÍTICA** | • Implementar logs detallados en controladores de webhook<br>• Validar firma de webhook (signature verification)<br>• Implementar reintentos automáticos<br>• Monitorear webhooks fallidos |
| **RQ-12** | **Pérdida de datos en cascada:** Eliminar un registro borra datos relacionados no deseados | Baja | Crítico | **CRÍTICA** | • Revisar configuración de cascade en entidades JPA<br>• Implementar soft delete en lugar de eliminación física<br>• Validar relaciones antes de eliminar<br>• Hacer backup antes de operaciones destructivas |

**Leyenda de Probabilidad:**
- **Alta:** >60% de ocurrencia
- **Media:** 30-60% de ocurrencia
- **Baja:** <30% de ocurrencia

**Leyenda de Impacto:**
- **Crítico:** Bloquea funcionalidad core, pérdida de datos, vulnerabilidad de seguridad grave
- **Alto:** Afecta funcionalidad importante, degrada experiencia de usuario significativamente
- **Medio:** Afecta funcionalidad secundaria, molestia para el usuario
- **Bajo:** Error estético, sin impacto funcional

---

## 4. CALENDARIO DEL PLAN DE PRUEBAS

| **FASE** | **ACTIVIDAD** | **FECHA INICIO** | **FECHA FIN** | **DURACIÓN** | **RESPONSABLE** | **ENTREGABLE** |
|---------|--------------|-----------------|--------------|-------------|----------------|---------------|
| **Fase 1** | **Diseño de casos de prueba** | 01/12/2025 | 03/12/2025 | 3 días | Yazid Acosta | • Documento de casos de prueba (55 casos)<br>• Matriz de trazabilidad |
| **Fase 2** | **Preparación del ambiente** | 02/12/2025 | 03/12/2025 | 2 días | Carlos Mayta<br>Jair Porras | • Ambiente configurado<br>• BD con datos de prueba<br>• Servidor local operativo |
| **Fase 3** | **Ejecución Ciclo 1** (Pruebas funcionales principales) | 04/12/2025 | 06/12/2025 | 3 días | Yazid Acosta<br>Keila Mateo | • 40 casos ejecutados<br>• Reporte de defectos ciclo 1<br>• Evidencias (screenshots) |
| **Fase 4** | **Corrección de defectos Ciclo 1** | 07/12/2025 | 09/12/2025 | 3 días | Carlos Mayta<br>Jair Porras | • Defectos críticos y altos corregidos<br>• Build actualizado |
| **Fase 5** | **Ejecución Ciclo 2** (Validación de correcciones + casos restantes) | 10/12/2025 | 12/12/2025 | 3 días | Yazid Acosta<br>Keila Mateo | • 55 casos ejecutados<br>• Reporte de defectos ciclo 2<br>• Evidencias actualizadas |
| **Fase 6** | **Pruebas de regresión** | 13/12/2025 | 14/12/2025 | 2 días | Yazid Acosta<br>Keila Mateo | • 31 casos críticos re-ejecutados<br>• Confirmación de estabilidad |
| **Fase 7** | **Corrección de defectos finales** | 15/12/2025 | 16/12/2025 | 2 días | Carlos Mayta<br>Jair Porras | • Defectos medios corregidos<br>• Build final |
| **Fase 8** | **Informe final y cierre** | 17/12/2025 | 18/12/2025 | 2 días | Yazid Acosta | • Plan de pruebas completo<br>• Reporte de cobertura<br>• Documentación de evidencias<br>• Recomendaciones |

**Duración total:** 18 días hábiles (01/12/2025 - 18/12/2025)

**Notas:**
- Las fechas pueden ajustarse según disponibilidad del equipo y complejidad de defectos encontrados.
- En caso de encontrarse defectos críticos en Ciclo 2, se agregará un Ciclo 3 de validación (3 días adicionales).
- La fase de regresión se enfoca en los 31 casos de prueba clasificados como "Críticos".

---

## 5. TRANSICIONES

### 5.1 Criterios de entrada

Para iniciar la ejecución del Plan de Pruebas, se deben cumplir los siguientes criterios:

| **ID** | **CRITERIO** | **RESPONSABLE** | **VERIFICACIÓN** |
|--------|-------------|----------------|-----------------|
| **CE-01** | **Código fuente completo y compilable:** Proyecto funcional en ambiente local sin errores de compilación | Desarrolladores | ✅ `./mvnw clean install` ejecuta exitosamente |
| **CE-02** | **Base de datos configurada y cargada:** PostgreSQL 17.4 instalado, BD `clinica_bd` creada con esquema completo | Carlos Mayta | ✅ Conexión exitosa desde aplicación<br>✅ Tablas creadas: persona, login, paciente, doctor, cita, pago, rol, codigo_verificacion, especialidad |
| **CE-03** | **Datos de prueba insertados:** Registros de prueba disponibles para cada entidad (mínimo 5 pacientes, 3 doctores, 1 admin, 10 citas) | Carlos Mayta<br>Jair Porras | ✅ Script SQL de datos de prueba ejecutado<br>✅ Usuarios de prueba documentados (DNI/contraseña) |
| **CE-04** | **Controladores y vistas operativas:** Todos los endpoints accesibles y templates Thymeleaf renderizando correctamente | Desarrolladores | ✅ Smoke test: acceder a /login, /register, /panelPac, /panelDoc, /panelAdmin sin errores 500 |
| **CE-05** | **Rutas de navegación configuradas:** SecurityConfig permite acceso según roles, redirecciones funcionan correctamente | Desarrolladores | ✅ Login exitoso redirige a panel correcto según rol<br>✅ Rutas protegidas bloquean acceso no autorizado |
| **CE-06** | **Servicios externos configurados:** Stripe, MercadoPago y SMTP Gmail configurados con credenciales válidas | Desarrolladores | ✅ Pago de prueba con tarjeta exitoso<br>✅ Correo de recuperación de contraseña enviado |
| **CE-07** | **Ambiente de pruebas estable:** Servidor local, navegadores, herramientas de testing disponibles | Equipo QA | ✅ Servidor arranca en puerto 8080<br>✅ Chrome/Edge instalados<br>✅ Conexión a internet estable |
| **CE-08** | **Casos de prueba diseñados:** Documento de casos de prueba completo y revisado | Yazid Acosta | ✅ 55 casos de prueba documentados<br>✅ Matriz de trazabilidad creada |
| **CE-09** | **Equipo de QA capacitado:** Equipo conoce funcionalidades del sistema y cómo ejecutar casos de prueba | Yazid Acosta | ✅ Sesión de training realizada<br>✅ Acceso a documentación técnica |

**Reunión de Go/No-Go:** El equipo completo valida estos criterios en reunión formal antes de iniciar Fase 3 (Ejecución Ciclo 1).

---

### 5.2 Criterios de salida

Para considerar completado el Plan de Pruebas y aprobar el sistema para despliegue, se deben cumplir:

| **ID** | **CRITERIO** | **MÉTRICA** | **VALOR MÍNIMO ACEPTABLE** |
|--------|-------------|------------|---------------------------|
| **CS-01** | **Sin errores críticos abiertos** | Defectos con severidad "Crítica" | **0 defectos críticos abiertos**<br>• Pagos funcionan correctamente<br>• Login y autenticación estables<br>• Citas se crean y modifican sin errores<br>• Sin vulnerabilidades de seguridad graves |
| **CS-02** | **Errores altos bajo control** | Defectos con severidad "Alta" | **≤ 2 defectos altos abiertos** (con workaround documentado)<br>• No afectan funcionalidad core<br>• Tienen plan de corrección post-release |
| **CS-03** | **Cobertura de pruebas completa** | Casos de prueba ejecutados | **100% de casos ejecutados** (55/55)<br>• 31 casos críticos: 100% PASS<br>• 20 casos altos: ≥95% PASS<br>• 4 casos medios: ≥90% PASS |
| **CS-04** | **Pruebas de regresión exitosas** | Re-ejecución de casos críticos | **100% de casos de regresión PASS** (31/31)<br>• No hay regresiones introducidas por correcciones |
| **CS-05** | **Casos de prueba de seguridad aprobados** | Casos de seguridad ejecutados | **≥16/18 casos de seguridad PASS**<br>• SQL Injection bloqueado<br>• XSS mitigado<br>• Autenticación robusta<br>• Sesiones seguras |
| **CS-06** | **Documentación completa** | Evidencias y reportes | ✅ Screenshots de casos ejecutados<br>✅ Reporte de defectos con logs<br>✅ Matriz de trazabilidad actualizada<br>✅ Informe final de pruebas |
| **CS-07** | **Aprobación del Product Owner** | Firma de aceptación | ✅ Demostración exitosa de funcionalidades<br>✅ Aprobación formal del equipo |
| **CS-08** | **Build estable disponible** | Versión final compilada | ✅ Build final etiquetado (v1.0)<br>✅ Código en repositorio actualizado<br>✅ Sin conflictos de merge |

**Tolerancia de defectos:**
- **Defectos Medios:** ≤5 abiertos (no bloquean release)
- **Defectos Bajos:** Ilimitados (se documentan para release futura)

**Acción si no se cumplen criterios:**
- Se detiene el despliegue y se inicia un ciclo adicional de corrección y pruebas.
- Se re-evalúan los criterios después de cada ciclo de corrección.

---

## 6. CONFIGURACIÓN DEL AMBIENTE DE PRUEBAS

El ambiente de pruebas está configurado con las siguientes especificaciones técnicas:

### 6.1 Hardware

| **COMPONENTE** | **ESPECIFICACIÓN** |
|---------------|-------------------|
| **Sistema Operativo** | Windows 10 Pro (64-bit) / Windows 11 |
| **Procesador** | Intel Core i5 o superior (mínimo 2.4 GHz) |
| **Memoria RAM** | Mínimo 8 GB (recomendado 16 GB) |
| **Disco Duro** | 50 GB de espacio libre |
| **Resolución de pantalla** | 1920x1080 (Full HD) para pruebas de UI |

### 6.2 Software y herramientas

| **COMPONENTE** | **VERSIÓN** | **PROPÓSITO** |
|---------------|------------|--------------|
| **Java JDK** | 21 (LTS) | Ejecución de aplicación Spring Boot |
| **Spring Boot** | 3.5.6 | Framework de la aplicación |
| **Maven** | 3.8+ (incluido en proyecto: `./mvnw`) | Build y gestión de dependencias |
| **PostgreSQL** | 17.4 | Base de datos principal |
| **Servidor de aplicaciones** | Tomcat embebido (Spring Boot) | Servidor web en puerto 8080 |
| **Navegadores** | • Google Chrome (última versión)<br>• Microsoft Edge (última versión) | Ejecución de pruebas funcionales y UI |
| **IDE (Opcional)** | IntelliJ IDEA / Eclipse / VS Code | Revisión de código y debugging |
| **Cliente de BD** | pgAdmin 4 / DBeaver | Verificación de datos en BD |
| **Herramientas de testing** | • Postman (pruebas de API)<br>• DevTools de Chrome (inspección de red) | Pruebas de integración y debugging |

### 6.3 Configuración de base de datos

```sql
-- Base de datos de pruebas
Database: clinica_bd
Host: localhost
Port: 5432
User: postgres
Password: GarraCrema123$

-- Tablas principales
Tables:
  - persona (PK: numero_documento)
  - login (PK: numero_documento, FK: id_rol)
  - paciente (PK: numero_documento)
  - doctor (PK: numero_documento, FK: id_especialidad)
  - especialidad (PK: id_especialidad)
  - cita (PK: id_cita)
  - pago (PK: id_pago, FK: id_cita)
  - rol (PK: id_rol)
  - codigo_verificacion (PK: id_codigo)
```

### 6.4 Usuarios de prueba

Los siguientes usuarios están pre-cargados en la base de datos para pruebas:

| **ROL** | **DNI** | **CONTRASEÑA** | **NOMBRE** | **CORREO** |
|---------|---------|---------------|-----------|-----------|
| Admin | 11111111 | Admin123 | Admin Principal | admin@clinica.com |
| Doctor | 22222222 | Doctor123 | Dr. Juan Pérez | doctor1@clinica.com |
| Doctor | 33333333 | Doctor123 | Dra. María López | doctor2@clinica.com |
| Paciente | 44444444 | Paciente123 | Carlos Ramírez | paciente1@gmail.com |
| Paciente | 55555555 | Paciente123 | Ana Torres | paciente2@gmail.com |
| Paciente | 66666666 | Paciente123 | Luis Gómez | paciente3@gmail.com |

**Nota:** Todas las contraseñas están encriptadas con BCrypt en la base de datos.

### 6.5 Servicios externos

| **SERVICIO** | **CONFIGURACIÓN** | **PROPÓSITO** |
|-------------|------------------|--------------|
| **Stripe** | • Public Key: `pk_test_51SapLl...`<br>• Secret Key: `sk_test_51SapLl...`<br>• Modo: Test | Procesamiento de pagos con tarjeta |
| **MercadoPago** | • Access Token: `APP_USR-424772...`<br>• Public Key: `APP_USR-00a9845f...`<br>• Modo: Test | Procesamiento de pagos en efectivo |
| **SMTP Gmail** | • Host: smtp.gmail.com<br>• Port: 587<br>• User: yalliconoe@gmail.com<br>• Password: App Password (dnqtlvfkhkghtcob)<br>• TLS: Enabled | Envío de correos (recuperación de contraseña) |

### 6.6 Datos de prueba

Se cargan los siguientes datos iniciales mediante script SQL:

- **3 Roles:** ROLE_ADMIN, ROLE_DOCTOR, ROLE_PACIENTE
- **5 Especialidades:** Cardiología, Pediatría, Traumatología, Medicina General, Dermatología
- **6 Usuarios:** 1 Admin, 2 Doctores, 3 Pacientes
- **10 Citas:** Con diferentes estados (Pendiente, Atendida, Cancelada)
- **5 Pagos:** Asociados a citas (algunos con Stripe, otros con MercadoPago)

### 6.7 Comandos de inicio del ambiente

```bash
# 1. Iniciar PostgreSQL (verificar que esté corriendo)
services.msc → PostgreSQL

# 2. Compilar el proyecto
./mvnw clean install

# 3. Iniciar la aplicación
./mvnw spring-boot:run

# 4. Acceder al sistema
http://localhost:8080/login
```

### 6.8 Validación del ambiente

Antes de iniciar pruebas, verificar:

1. ✅ Servidor arranca sin errores en puerto 8080
2. ✅ Login funcional con usuarios de prueba
3. ✅ Redirección a paneles según rol funciona
4. ✅ Base de datos tiene datos cargados (verificar en pgAdmin)
5. ✅ Pago de prueba con tarjeta Stripe funciona (usar tarjeta test: 4242 4242 4242 4242)
6. ✅ Envío de correo funciona (probar recuperación de contraseña)

---

## 7. PRUEBAS AL SISTEMA DESARROLLADO

### 7.1 Módulos del sistema

El sistema **Clínica-Citas** está organizado en los siguientes módulos funcionales que serán objeto de pruebas:

| **MÓDULO** | **DESCRIPCIÓN** | **PRIORIDAD** | **CASOS DE PRUEBA** |
|-----------|----------------|--------------|-------------------|
| **1. Autenticación y Seguridad** | Login por DNI, registro de pacientes, recuperación de contraseña, gestión de sesiones, protección de rutas por rol | **CRÍTICA** | CP-01 a CP-13<br>(13 casos) |
| **2. Gestión de Pacientes** | Perfil del paciente, modificación de datos personales, visualización de historial de citas | **ALTA** | CP-14 a CP-17<br>(4 casos) |
| **3. Gestión de Doctores** | Visualización de citas asignadas, modificación de estado de cita, historial completo, actualización de observaciones médicas | **ALTA** | CP-18 a CP-22<br>(5 casos) |
| **4. Reservación y Modificación de Citas** | Reserva de cita por paciente, cancelación, validación de horarios, modificación por doctor | **CRÍTICA** | CP-23 a CP-27<br>(5 casos) |
| **5. Gestión de Pagos** | Pago con tarjeta (Stripe), pago en efectivo (PagoEfectivo), confirmación vía webhook, historial de pagos | **CRÍTICA** | CP-28 a CP-32<br>(5 casos) |
| **6. Panel de Administración** | Visualización de todos los pacientes, búsqueda, visualización de todas las citas, reportes básicos | **MEDIA** | CP-33 a CP-37<br>(5 casos) |
| **7. Interfaz de Usuario** | Navegación entre pantallas, validación de formularios, mensajes de error/éxito, diseño responsive | **ALTA** | CP-38 a CP-40<br>(3 casos) |
| **8. Base de Datos e Integridad** | Creación de registros, actualización, eliminación en cascada, validación de relaciones | **ALTA** | CP-41 a CP-45<br>(5 casos) |
| **9. Seguridad Avanzada** | SQL Injection, XSS, CSRF, validación de entrada, autorización por rol | **CRÍTICA** | CP-46 a CP-55<br>(10 casos) |

**Total:** 55 casos de prueba distribuidos en 9 módulos

---

### 7.2 Priorización de pruebas

Las pruebas se ejecutarán en el siguiente orden de prioridad:

#### **Prioridad 1 - CRÍTICA (31 casos):**
Funcionalidades core sin las cuales el sistema no puede operar:
- ✅ Login y autenticación (CP-01 a CP-04)
- ✅ Recuperación de contraseña (CP-11 a CP-13)
- ✅ Reserva de citas (CP-23 a CP-27)
- ✅ Pagos (CP-28 a CP-32)
- ✅ Seguridad básica (CP-46 a CP-55)

**Criterio:** Si alguno de estos casos falla, se bloquea el release.

#### **Prioridad 2 - ALTA (20 casos):**
Funcionalidades importantes que afectan la experiencia del usuario:
- ✅ Registro de pacientes (CP-05 a CP-10)
- ✅ Gestión de perfil paciente (CP-14 a CP-17)
- ✅ Gestión de citas doctor (CP-18 a CP-22)
- ✅ Navegación y UI (CP-38 a CP-40)
- ✅ Integridad de BD (CP-41 a CP-45)

**Criterio:** Defectos pueden tener workaround temporal, pero deben corregirse antes del release.

#### **Prioridad 3 - MEDIA (4 casos):**
Funcionalidades secundarias o administrativas:
- ✅ Panel de administración (CP-33 a CP-37)

**Criterio:** Defectos pueden dejarse para release futuro si no hay tiempo.

---

### 7.3 Estrategia de testing por módulo

#### **Módulo 1: Autenticación y Seguridad**
- **Enfoque:** Validar que solo usuarios autorizados accedan al sistema y que las contraseñas sean seguras.
- **Técnicas:** Partición de equivalencia (credenciales válidas/inválidas), análisis de valores límite (longitud de contraseña), pruebas negativas (SQL Injection, XSS).
- **Cobertura:** 100% de flujos de autenticación (login, registro, recuperación de contraseña).

#### **Módulo 2: Gestión de Pacientes**
- **Enfoque:** Validar que los pacientes puedan gestionar su perfil y visualizar su historial correctamente.
- **Técnicas:** Pruebas de CRUD (Create, Read, Update), validación de datos (DNI, correo, celular).
- **Cobertura:** 100% de operaciones sobre entidad Paciente.

#### **Módulo 3: Gestión de Doctores**
- **Enfoque:** Validar que los doctores puedan ver y modificar citas asignadas.
- **Técnicas:** Pruebas de flujo de trabajo, validación de estados (Pendiente → Atendida/Cancelada).
- **Cobertura:** 100% de operaciones sobre Cita desde perspectiva del doctor.

#### **Módulo 4: Reservación y Modificación de Citas**
- **Enfoque:** Validar que las citas se creen, modifiquen y cancelen correctamente sin duplicados.
- **Técnicas:** Pruebas de concurrencia (múltiples usuarios reservando mismo horario), validación de horarios (fechas pasadas, horarios inválidos).
- **Cobertura:** 100% de flujos de citas (crear, modificar, cancelar, visualizar).

#### **Módulo 5: Gestión de Pagos**
- **Enfoque:** Validar que los pagos se procesen correctamente y se registren en BD.
- **Técnicas:** Pruebas de integración con APIs externas (Stripe, MercadoPago), validación de webhooks, pruebas de montos (positivos, negativos, cero).
- **Cobertura:** 100% de flujos de pago (tarjeta exitosa, tarjeta rechazada, efectivo simulado).

#### **Módulo 6: Panel de Administración**
- **Enfoque:** Validar que el administrador pueda visualizar y buscar información.
- **Técnicas:** Pruebas de búsqueda, filtrado, ordenamiento.
- **Cobertura:** 80% (funcionalidad de solo lectura, no crítica).

#### **Módulo 7: Interfaz de Usuario**
- **Enfoque:** Validar navegación, validación de formularios, mensajes de error.
- **Técnicas:** Pruebas exploratorias, testing cross-browser (Chrome, Edge), responsive testing (desktop, tablet).
- **Cobertura:** 100% de pantallas principales (login, registro, paneles, historial).

#### **Módulo 8: Base de Datos e Integridad**
- **Enfoque:** Validar que las operaciones CRUD no corrompan datos y las relaciones se mantengan.
- **Técnicas:** Pruebas de integridad referencial, validación de cascadas, queries SQL manuales.
- **Cobertura:** 100% de relaciones críticas (Persona-Login-Paciente, Cita-Pago).

#### **Módulo 9: Seguridad Avanzada**
- **Enfoque:** Validar que el sistema resista ataques comunes.
- **Técnicas:** Pruebas de penetración básicas (SQL Injection, XSS), análisis de headers HTTP, validación de sesiones.
- **Cobertura:** 100% de vulnerabilidades OWASP Top 10 aplicables.

---

## 8. EJECUCIÓN DE PRUEBAS

### 8.1 Participantes claves

El equipo de pruebas está conformado por los siguientes roles:

| **NOMBRE** | **ROL** | **RESPONSABILIDADES ESPECÍFICAS** | **CONTACTO** |
|-----------|---------|----------------------------------|-------------|
| **Acosta Ticona Yazid** | QA Lead / Test Manager | • Diseño y documentación de casos de prueba<br>• Coordinación de ciclos de prueba<br>• Reporte de métricas y KPIs<br>• Aprobación de criterios de salida<br>• Comunicación con stakeholders<br>• Ejecución de casos críticos (CP-01 a CP-32) | yazid.acosta@clinica.com |
| **Mateo Luis Keila** | QA Tester | • Ejecución de casos de prueba funcionales<br>• Documentación de defectos en detalle<br>• Validación de correcciones (re-testing)<br>• Ejecución de regresión<br>• Captura de evidencias (screenshots, videos)<br>• Ejecución de casos de seguridad (CP-46 a CP-55) | keila.mateo@clinica.com |
| **Mayta Orozco Carlos** | Backend Developer / QA Support | • Corrección de defectos backend (controladores, servicios, repositorios)<br>• Soporte en reproducción de bugs<br>• Validación de queries SQL<br>• Ejecución de pruebas de integración (BD, APIs)<br>• Revisión de logs y debugging | carlos.mayta@clinica.com |
| **Porras Palpa Jair** | FullStack Developer / QA Support | • Corrección de defectos frontend (HTML, CSS, JS)<br>• Corrección de defectos backend (controladores)<br>• Soporte en configuración de ambiente<br>• Ejecución de pruebas de UI/UX<br>• Generación de builds para testing | jair.porras@clinica.com |

**Comunicación:**
- **Daily Standup:** 9:00 AM (15 minutos)
- **Reunión de revisión de defectos:** Lunes y Jueves 3:00 PM (30 minutos)
- **Reporte de progreso:** Viernes 5:00 PM (email semanal)

---

### 8.2 Seguimiento de casos de prueba y defectos/fallas

#### 8.2.1 Plantilla de caso de prueba

Cada caso de prueba sigue el siguiente formato:

| **CAMPO** | **DESCRIPCIÓN** |
|----------|----------------|
| **ID** | Identificador único (ej: CP-01) |
| **Módulo** | Módulo al que pertenece (ej: Autenticación) |
| **Prioridad** | Crítica / Alta / Media / Baja |
| **Precondiciones** | Estado inicial requerido antes de ejecutar |
| **Pasos de ejecución** | Lista numerada de pasos a seguir |
| **Datos de entrada** | Valores específicos a usar en formularios |
| **Resultado esperado** | Comportamiento correcto del sistema |
| **Resultado obtenido** | Comportamiento real (se llena durante ejecución) |
| **Estado** | PASS / FAIL / BLOCKED / NOT RUN |
| **Defecto asociado** | ID del defecto si el caso falló |
| **Ejecutado por** | Nombre del tester |
| **Fecha de ejecución** | DD/MM/YYYY |

---

#### 8.2.2 Casos de prueba principales

A continuación, se listan los casos de prueba más críticos del sistema:

| **ID** | **MÓDULO** | **CASO DE PRUEBA** | **PRIORIDAD** | **RESULTADO ESPERADO** |
|--------|-----------|-------------------|--------------|----------------------|
| **CP-01** | Autenticación | Login exitoso como Paciente | CRÍTICA | Usuario ingresa DNI/contraseña válidos → Redirige a /panelPac |
| **CP-02** | Autenticación | Login exitoso como Doctor | CRÍTICA | Usuario ingresa DNI/contraseña válidos → Redirige a /panelDoc |
| **CP-03** | Autenticación | Login exitoso como Admin | CRÍTICA | Usuario ingresa DNI/contraseña válidos → Redirige a /panelAdmin |
| **CP-04** | Autenticación | Login con credenciales inválidas | CRÍTICA | Usuario ingresa DNI/contraseña incorrectos → Muestra mensaje de error "Credenciales inválidas" |
| **CP-05** | Autenticación | Registro de paciente con datos válidos | ALTA | Usuario completa formulario correctamente → Crea Persona, Login, Paciente → Redirige a login con mensaje de éxito |
| **CP-06** | Autenticación | Registro con DNI duplicado | ALTA | Usuario intenta registrar DNI existente → Muestra error "DNI ya registrado" |
| **CP-07** | Autenticación | Registro con correo inválido | ALTA | Usuario ingresa correo sin @ → Muestra error "Correo electrónico inválido" |
| **CP-08** | Autenticación | Registro con contraseña débil | ALTA | Usuario ingresa contraseña <8 caracteres → Muestra error "La contraseña debe tener al menos 8 caracteres" |
| **CP-09** | Autenticación | Registro con campos vacíos | ALTA | Usuario deja campos obligatorios vacíos → Muestra error "Campos obligatorios incompletos" |
| **CP-10** | Autenticación | Validación de contraseña encriptada | ALTA | Contraseña almacenada en BD está hasheada con BCrypt (no texto plano) |
| **CP-11** | Recuperación | Solicitar código de verificación con correo válido | CRÍTICA | Usuario ingresa correo registrado → Envía código de 6 dígitos por email → Redirige a /verificar-codigo |
| **CP-12** | Recuperación | Validar código correcto | CRÍTICA | Usuario ingresa código válido recibido → Marca código como usado → Redirige a /nueva-password |
| **CP-13** | Recuperación | Actualizar contraseña con validación robusta | CRÍTICA | Usuario ingresa contraseña con 8+ caracteres, 1 mayúscula, 1 número → Actualiza contraseña en BD con BCrypt → Redirige a /login |
| **CP-14** | Paciente | Ver perfil completo | ALTA | Paciente accede a /panelPac/perfil → Muestra nombre, DNI, correo, celular, fecha nacimiento, sexo, grupo sanguíneo |
| **CP-15** | Paciente | Modificar datos personales | ALTA | Paciente edita correo/celular → Guarda cambios → Actualiza en BD → Muestra mensaje de éxito |
| **CP-16** | Paciente | Ver historial de citas | ALTA | Paciente accede a /paciente/citas → Muestra todas sus citas ordenadas por fecha (pendientes, atendidas, canceladas) |
| **CP-17** | Paciente | Validación de campos en modificación de perfil | ALTA | Paciente ingresa correo sin @ → Muestra error "Correo inválido" |
| **CP-18** | Doctor | Ver citas del día | ALTA | Doctor accede a /panelDoc → Muestra solo citas de hoy ordenadas por hora |
| **CP-19** | Doctor | Ver historial completo de citas | ALTA | Doctor accede a /doctor/citas → Muestra todas sus citas (pendientes, atendidas, canceladas) organizadas por estado |
| **CP-20** | Doctor | Modificar estado de cita a Atendida | ALTA | Doctor accede a /doctor/citas/{id} → Cambia estado a ATENDIDA → Guarda → Estado actualizado en BD |
| **CP-21** | Doctor | Modificar estado de cita a Cancelada | ALTA | Doctor cancela cita → Estado cambia a CANCELADA → Muestra en sección "Canceladas" |
| **CP-22** | Doctor | Agregar observaciones médicas | ALTA | Doctor ingresa observaciones → Guarda → Se almacenan en BD asociadas a la cita |
| **CP-23** | Citas | Reservar cita con horario disponible | CRÍTICA | Paciente selecciona doctor, fecha futura, hora disponible → Crea cita con estado PENDIENTE → Redirige a /pago |
| **CP-24** | Citas | Reservar cita con horario ocupado | CRÍTICA | Paciente intenta reservar horario ya ocupado → Muestra error "Horario no disponible" |
| **CP-25** | Citas | Validar fecha pasada | CRÍTICA | Paciente intenta reservar cita con fecha pasada → Muestra error "No se pueden reservar citas en fechas pasadas" |
| **CP-26** | Citas | Cancelar cita pendiente | ALTA | Paciente cancela cita con estado PENDIENTE → Estado cambia a CANCELADA → Muestra mensaje de confirmación |
| **CP-27** | Citas | Ver detalles de cita | ALTA | Usuario (paciente/doctor) accede a detalles → Muestra fecha, hora, doctor, paciente, especialidad, estado, monto |
| **CP-28** | Pagos | Pagar cita con tarjeta Stripe exitoso | CRÍTICA | Paciente ingresa tarjeta válida (4242...) → Stripe confirma pago → Crea registro Pago en BD con estado COMPLETED → Redirige a confirmación |
| **CP-29** | Pagos | Pagar cita con tarjeta rechazada | CRÍTICA | Paciente ingresa tarjeta inválida → Stripe rechaza → Muestra error "Pago rechazado" → No crea registro de pago |
| **CP-30** | Pagos | Simular pago en efectivo (PagoEfectivo) | CRÍTICA | Paciente selecciona pago en efectivo → Genera código de pago → Redirige a página de confirmación simulada → Crea registro Pago con estado PENDING |
| **CP-31** | Pagos | Webhook de Stripe actualiza estado | CRÍTICA | Stripe envía webhook de confirmación → Sistema recibe → Actualiza estado de pago a COMPLETED → Log registrado |
| **CP-32** | Pagos | Ver historial de pagos | ALTA | Paciente accede a historial → Muestra lista de pagos (monto, fecha, método, estado) |
| **CP-33** | Admin | Ver todos los pacientes | MEDIA | Admin accede a /panelAdmin/pacientes → Muestra lista completa de pacientes (nombre, DNI, correo, estado) |
| **CP-34** | Admin | Buscar paciente por DNI | MEDIA | Admin busca por DNI → Muestra resultados coincidentes |
| **CP-35** | Admin | Ver todas las citas | MEDIA | Admin accede a /panelAdmin/citas → Muestra todas las citas del sistema ordenadas por fecha |
| **CP-36** | Admin | Filtrar citas por estado | MEDIA | Admin filtra por estado PENDIENTE → Muestra solo citas pendientes |
| **CP-37** | Admin | Generar reporte básico | MEDIA | Admin accede a reportes → Muestra estadísticas (total pacientes, total citas, ingresos) |
| **CP-38** | UI | Navegación entre pantallas | ALTA | Usuario hace clic en botón "Historial" → Navega correctamente a /paciente/citas sin errores 404 |
| **CP-39** | UI | Validación de formularios en frontend | ALTA | Usuario intenta enviar formulario con campos vacíos → Muestra mensajes de validación HTML5 antes de enviar al backend |
| **CP-40** | UI | Mensajes de error y éxito | ALTA | Sistema muestra mensajes claros (ej: "Cita creada exitosamente", "Error al procesar pago") |
| **CP-41** | Base de Datos | Crear paciente completo | ALTA | Registro crea 3 entidades: Persona → Login → Paciente en una transacción |
| **CP-42** | Base de Datos | Validar integridad referencial | ALTA | No se puede crear Login sin Persona existente (FK violation) |
| **CP-43** | Base de Datos | Cascada de eliminación | ALTA | Eliminar Persona elimina Login y Paciente asociados |
| **CP-44** | Base de Datos | Crear cita con pago asociado | ALTA | Crear cita genera registro en tabla Cita y Pago en una transacción |
| **CP-45** | Base de Datos | Validar constraint único | ALTA | No se pueden crear dos citas con mismo doctor + fecha + hora (constraint único) |
| **CP-46** | Seguridad | Protección contra SQL Injection en login | CRÍTICA | Usuario ingresa `' OR '1'='1` en campo DNI → Sistema no ejecuta query SQL maliciosa → Login falla |
| **CP-47** | Seguridad | Protección contra XSS en formularios | CRÍTICA | Usuario ingresa `<script>alert('XSS')</script>` en nombre → Sistema escapa HTML → No ejecuta script |
| **CP-48** | Seguridad | Acceso no autorizado a panel doctor | CRÍTICA | Paciente intenta acceder a /panelDoc → Sistema redirige a /login o muestra error 403 Forbidden |
| **CP-49** | Seguridad | Acceso no autorizado a panel admin | CRÍTICA | Doctor intenta acceder a /panelAdmin → Sistema bloquea acceso (403 Forbidden) |
| **CP-50** | Seguridad | Sesión expira después de inactividad | ALTA | Usuario inactivo por 30 minutos → Sesión expira → Redirige a /login al intentar acceder a página protegida |
| **CP-51** | Seguridad | Logout cierra sesión correctamente | ALTA | Usuario hace logout → Sesión se invalida → No puede acceder a páginas protegidas sin re-login |
| **CP-52** | Seguridad | Validación de entrada en backend | ALTA | Usuario envía DNI con letras → Backend valida con regex `[0-9]{8,12}` → Rechaza entrada inválida |
| **CP-53** | Seguridad | Validación de monto de pago | CRÍTICA | Sistema valida que monto de pago sea > 0 → Rechaza montos negativos o cero |
| **CP-54** | Seguridad | Verificación de firma de webhook | CRÍTICA | Sistema valida que webhook de Stripe tenga firma válida → Rechaza webhooks no firmados |
| **CP-55** | Seguridad | Log de operaciones críticas | ALTA | Sistema registra en consola: login exitoso, login fallido, creación de cita, cambio de estado, pago procesado |

---

#### 8.2.3 Plantilla de reporte de defectos

| **CAMPO** | **DESCRIPCIÓN** |
|----------|----------------|
| **ID Defecto** | Identificador único (ej: DEF-001) |
| **Severidad** | Crítica / Alta / Media / Baja |
| **Módulo** | Módulo afectado |
| **Caso de prueba asociado** | ID del caso de prueba (ej: CP-28) |
| **Resumen** | Descripción breve del defecto (1 línea) |
| **Pasos para reproducir** | Lista numerada de pasos exactos |
| **Resultado obtenido** | Comportamiento actual (incorrecto) |
| **Resultado esperado** | Comportamiento correcto |
| **Evidencias** | Screenshots, logs, videos |
| **Ambiente** | Windows 10, Chrome 120, BD clinica_bd |
| **Reportado por** | Nombre del tester |
| **Fecha de reporte** | DD/MM/YYYY |
| **Asignado a** | Desarrollador responsable |
| **Estado** | Abierto / En Progreso / Resuelto / Cerrado / Rechazado |
| **Fecha de corrección** | DD/MM/YYYY (si aplica) |

**Ejemplo de defecto:**

```
ID: DEF-001
Severidad: CRÍTICA
Módulo: Pagos
Caso asociado: CP-28
Resumen: Pago con tarjeta Stripe no actualiza estado en BD

Pasos para reproducir:
1. Login como paciente (DNI: 44444444)
2. Reservar cita con Dr. Juan Pérez para mañana 10:00
3. Seleccionar "Pagar con tarjeta"
4. Ingresar tarjeta test: 4242 4242 4242 4242, CVV: 123, Exp: 12/25
5. Hacer clic en "Pagar"

Resultado obtenido:
- Stripe confirma el pago exitosamente
- Redirige a página de confirmación
- Al revisar BD, tabla Pago no tiene registro del pago
- Al revisar consola, aparece error: NullPointerException en PagoController línea 87

Resultado esperado:
- Stripe confirma pago
- Se crea registro en tabla Pago con estado COMPLETED
- Se asocia a la cita correspondiente
- No hay errores en consola

Evidencias:
- Screenshot de confirmación de Stripe (adjunto)
- Log de consola con stacktrace (adjunto)
- Query SQL mostrando tabla Pago vacía (adjunto)

Ambiente: Windows 10, Chrome 120, BD clinica_bd, Java 21
Reportado por: Yazid Acosta
Fecha: 05/12/2025
Asignado a: Carlos Mayta
Estado: Abierto
```

---

### 8.3 Gestión de liberación

La gestión de builds y releases sigue el siguiente proceso:

#### 8.3.1 Proceso de generación de build

1. **Desarrolladores completan funcionalidad** en rama de desarrollo (`feature/*` o `dev`)
2. **Commit y push** a repositorio Git
3. **Merge a rama `main`** después de revisión de código
4. **Generación de build:**
   ```bash
   ./mvnw clean package
   ```
   Genera archivo `clinica-citas-1.0.jar` en carpeta `target/`

5. **Etiquetado de versión:**
   ```bash
   git tag -a v1.0-RC1 -m "Release Candidate 1 para pruebas"
   git push origin v1.0-RC1
   ```

6. **Notificación a QA:** Desarrolladores informan a equipo QA que nuevo build está listo para pruebas

#### 8.3.2 Ambiente de despliegue

**Desarrollo (Testing):**
- Servidor local en `localhost:8080`
- Base de datos: `clinica_bd` (PostgreSQL local)
- Método de despliegue: `./mvnw spring-boot:run`
- Usado por equipo de QA para pruebas

**Producción (Futuro):**
- Servidor cloud (AWS / Heroku / Azure)
- Base de datos: PostgreSQL remoto
- Método de despliegue: `java -jar clinica-citas-1.0.jar`
- Requiere cumplir criterios de salida del Plan de Pruebas

#### 8.3.3 Versionamiento

El proyecto sigue el esquema **Semantic Versioning (SemVer)**:

```
v[MAJOR].[MINOR].[PATCH]-[LABEL]

Ejemplo: v1.0.0-RC1
```

- **MAJOR (1):** Versión principal del sistema
- **MINOR (0):** Nuevas funcionalidades sin romper compatibilidad
- **PATCH (0):** Corrección de bugs
- **LABEL:** RC (Release Candidate), BETA, STABLE

**Historial de versiones:**

| **VERSIÓN** | **FECHA** | **DESCRIPCIÓN** | **ESTADO** |
|------------|----------|----------------|-----------|
| v0.1.0 | 15/11/2025 | Implementación inicial: Login, Registro, CRUD básico | Desarrollo |
| v0.2.0 | 22/11/2025 | Agregado: Gestión de citas, Pagos con Stripe | Desarrollo |
| v0.3.0 | 29/11/2025 | Agregado: Recuperación de contraseña, Historial doctor | Desarrollo |
| v1.0.0-RC1 | 04/12/2025 | Release Candidate 1 - Listo para Ciclo 1 de pruebas | Testing |
| v1.0.0-RC2 | 10/12/2025 | Release Candidate 2 - Correcciones Ciclo 1 | Testing |
| v1.0.0 | 18/12/2025 | Release Estable - Aprobado para producción | Aprobado |

#### 8.3.4 Criterios de promoción de build

Para promover un build de **Testing → Producción**:

1. ✅ Todos los criterios de salida cumplidos (ver sección 5.2)
2. ✅ 100% de casos críticos PASS
3. ✅ 0 defectos críticos abiertos
4. ✅ ≤2 defectos altos abiertos (con workaround)
5. ✅ Regresión completa ejecutada exitosamente
6. ✅ Aprobación formal del Product Owner
7. ✅ Documentación actualizada (README, guías de usuario)
8. ✅ Plan de rollback definido en caso de fallas en producción

---

### 8.4 Ciclo de pruebas

El proceso de testing se organiza en **ciclos iterativos** para asegurar cobertura completa y corrección de defectos:

#### **Ciclo 1: Pruebas Funcionales Iniciales**
**Duración:** 3 días (04/12 - 06/12)
**Build:** v1.0.0-RC1

**Actividades:**
1. Ejecución de casos de prueba prioritarios (CP-01 a CP-40) - 40 casos
2. Documentación de defectos encontrados
3. Captura de evidencias (screenshots, logs)
4. Reporte de progreso diario

**Entregables:**
- Reporte de ejecución Ciclo 1 (40 casos ejecutados)
- Lista de defectos (estimado: 10-15 defectos)
- Métricas: % PASS/FAIL, defectos por severidad

**Criterio de éxito:**
- ≥60% de casos PASS
- Todos los defectos críticos identificados y reportados

---

#### **Corrección de Defectos Ciclo 1**
**Duración:** 3 días (07/12 - 09/12)

**Actividades:**
1. Desarrolladores corrigen defectos críticos y altos
2. QA valida correcciones (re-testing)
3. Generación de nuevo build (v1.0.0-RC2)

**Entregables:**
- Build v1.0.0-RC2 con correcciones
- Reporte de defectos resueltos

---

#### **Ciclo 2: Validación de Correcciones + Casos Restantes**
**Duración:** 3 días (10/12 - 12/12)
**Build:** v1.0.0-RC2

**Actividades:**
1. Re-ejecución de casos que fallaron en Ciclo 1 (validar correcciones)
2. Ejecución de casos restantes (CP-41 a CP-55) - 15 casos
3. Documentación de nuevos defectos (si aplica)

**Entregables:**
- Reporte de ejecución Ciclo 2 (55 casos ejecutados)
- Lista de defectos nuevos o reabiertos
- Métricas: % PASS/FAIL, tendencia vs Ciclo 1

**Criterio de éxito:**
- ≥90% de casos PASS
- 0 defectos críticos abiertos
- ≤5 defectos altos abiertos

---

#### **Ciclo 3: Regresión**
**Duración:** 2 días (13/12 - 14/12)
**Build:** v1.0.0-RC2 (o RC3 si hubo correcciones adicionales)

**Actividades:**
1. Re-ejecución de todos los casos críticos (31 casos)
2. Validar que correcciones no introdujeron regresiones
3. Ejecución de pruebas exploratorias (no scripted)

**Entregables:**
- Reporte de regresión (31 casos ejecutados)
- Confirmación de estabilidad del sistema

**Criterio de éxito:**
- 100% de casos de regresión PASS
- No se detectan regresiones

---

#### **Corrección Final**
**Duración:** 2 días (15/12 - 16/12)

**Actividades:**
1. Corrección de defectos medios/bajos remanentes
2. Validación final por QA
3. Generación de build final (v1.0.0)

---

#### **Ciclo 4: Aceptación (Opcional)**
**Duración:** 1 día (17/12)
**Build:** v1.0.0

**Actividades:**
1. Demostración al Product Owner
2. Pruebas de aceptación por usuario final
3. Aprobación formal

**Criterio de éxito:**
- Aprobación del Product Owner
- Sistema cumple todos los requisitos funcionales

---

### 8.5 Horario o ventanas de pruebas

Para asegurar coordinación y disponibilidad del equipo, se establecen las siguientes ventanas de pruebas:

#### **Horario de trabajo del equipo QA:**

| **DÍA** | **HORARIO** | **ACTIVIDAD** |
|---------|-----------|--------------|
| **Lunes a Viernes** | 9:00 AM - 6:00 PM | Ejecución de pruebas, documentación de defectos |
| **Lunes a Viernes** | 9:00 AM - 9:15 AM | Daily standup (sincronización del equipo) |
| **Lunes y Jueves** | 3:00 PM - 3:30 PM | Reunión de revisión de defectos con desarrolladores |
| **Viernes** | 5:00 PM - 6:00 PM | Reporte semanal y planificación siguiente semana |

#### **Disponibilidad de desarrolladores para soporte:**

| **DÍA** | **HORARIO** | **DISPONIBILIDAD** |
|---------|-----------|-------------------|
| **Lunes a Viernes** | 10:00 AM - 12:00 PM | Alta (soporte prioritario a QA para reproducción de bugs) |
| **Lunes a Viernes** | 2:00 PM - 5:00 PM | Media (desarrollo de correcciones) |
| **Lunes a Viernes** | 5:00 PM - 6:00 PM | Baja (deployment de builds para testing) |

#### **Ventanas críticas para despliegue de builds:**

- **Martes y Jueves:** 6:00 PM - 6:30 PM
  - Despliegue de builds con correcciones para validación al día siguiente
- **Viernes:** 6:00 PM
  - Generación de build semanal estable

#### **Restricciones:**

- **No se ejecutan pruebas:**
  - Sábados y Domingos (equipo no disponible)
  - Feriados nacionales
  - Durante mantenimiento programado de BD (notificado con 24h de anticipación)

- **Ventana de mantenimiento:**
  - Miércoles 7:00 PM - 8:00 PM (reinicio de servidor, actualización de BD)
  - QA debe completar ejecución de casos antes de esta ventana

#### **Horario de disponibilidad de servicios externos:**

| **SERVICIO** | **DISPONIBILIDAD** | **NOTAS** |
|-------------|-------------------|----------|
| **Stripe API (Test Mode)** | 24/7 | Sin restricciones |
| **MercadoPago API (Test Mode)** | 24/7 | Ocasionalmente en mantenimiento (notificado en status page) |
| **Gmail SMTP** | 24/7 | Límite de 500 correos/día en cuenta gratuita |

---

## 9. RIESGOS Y CONTINGENCIAS

Los siguientes riesgos han sido identificados para el proceso de pruebas, junto con sus planes de contingencia:

| **ID** | **RIESGO** | **PROBABILIDAD** | **IMPACTO** | **PLAN DE CONTINGENCIA** | **RESPONSABLE** |
|--------|-----------|-----------------|------------|-------------------------|----------------|
| **RP-01** | **Retraso en corrección de defectos críticos** | Media | Alto | • Escalar con desarrolladores para priorización<br>• Asignar segundo desarrollador al defecto<br>• Extender Ciclo 1 por 2 días adicionales<br>• Mover casos no críticos a Ciclo 2 | Yazid Acosta (QA Lead) |
| **RP-02** | **Ambiente de pruebas inestable** (servidor cae frecuentemente) | Baja | Alto | • Documentar logs de caídas<br>• Coordinar con desarrolladores para debugging<br>• Usar ambiente alternativo (otro laptop del equipo)<br>• Pausar ejecución hasta estabilizar ambiente | Carlos Mayta (Dev Backend) |
| **RP-03** | **Base de datos corrupta o con datos incorrectos** | Baja | Medio | • Restaurar BD desde backup del día anterior<br>• Re-ejecutar script SQL de datos de prueba<br>• Validar integridad con queries de verificación<br>• Documentar procedimiento de backup diario | Carlos Mayta (Dev Backend) |
| **RP-04** | **Tester no disponible por enfermedad** | Media | Medio | • Redistribuir casos de prueba entre equipo restante<br>• Priorizar solo casos críticos si capacidad limitada<br>• Extender ventana de pruebas por 1-2 días<br>• Capacitación cruzada entre testers | Yazid Acosta (QA Lead) |
| **RP-05** | **API externa (Stripe/MercadoPago) caída durante pruebas** | Baja | Medio | • Postponer casos de pago hasta que servicio se restablezca<br>• Ejecutar otros módulos mientras tanto<br>• Verificar status page de servicio: status.stripe.com<br>• Documentar incidencia en reporte | Keila Mateo (QA Tester) |
| **RP-06** | **Defectos encontrados son mayores a lo estimado** (>20 defectos) | Media | Alto | • Priorizar corrección de críticos y altos<br>• Aplazar corrección de medios/bajos para post-release<br>• Agregar Ciclo 3 de validación (3 días adicionales)<br>• Re-evaluar criterios de salida con equipo | Yazid Acosta (QA Lead) |
| **RP-07** | **Regresión detectada en Ciclo 2** (corrección rompe funcionalidad existente) | Media | Alto | • Revertir corrección problemática<br>• Analizar causa raíz con desarrolladores<br>• Re-diseñar corrección con enfoque menos invasivo<br>• Re-ejecutar casos afectados | Desarrolladores + QA |
| **RP-08** | **Pérdida de evidencias** (screenshots, logs borrados accidentalmente) | Baja | Medio | • Backup diario de carpeta de evidencias en Google Drive<br>• Re-ejecutar casos afectados si es crítico<br>• Usar herramientas de recuperación de archivos<br>• Establecer política de backup automático | Equipo QA |
| **RP-09** | **Cambio de requisitos durante pruebas** | Baja | Alto | • Evaluar impacto de cambio en casos de prueba<br>• Negociar con stakeholder: implementar en v2.0 post-release<br>• Si es crítico: ajustar casos, extender calendario<br>• Documentar cambio en Historial de Cambios | Yazid Acosta (QA Lead) |
| **RP-10** | **Falta de claridad en requisitos** (comportamiento esperado ambiguo) | Media | Medio | • Contactar con Product Owner para clarificación<br>• Documentar decisión tomada en caso de prueba<br>• Marcar caso como BLOCKED hasta obtener respuesta<br>• Continuar con otros casos mientras tanto | Yazid Acosta (QA Lead) |
| **RP-11** | **Infraestructura limitada** (solo 2-3 laptops para pruebas) | Baja | Bajo | • Coordinar horarios de uso de equipos<br>• Priorizar casos que requieren navegadores específicos<br>• Usar máquinas virtuales si es posible<br>• Ejecutar casos en paralelo cuando sea factible | Equipo QA |
| **RP-12** | **Gmail bloquea cuenta por spam** (exceso de correos de recuperación) | Baja | Medio | • Usar cuenta de correo alternativa para pruebas<br>• Espaciar ejecución de casos de recuperación (10 min entre cada uno)<br>• Validar límite diario de Gmail (500 correos/día)<br>• Configurar dominio propio SMTP para producción | Desarrolladores |

---

### **Estrategia general de mitigación:**

1. **Comunicación proactiva:** Reportar riesgos materializados inmediatamente al equipo en Daily Standup
2. **Documentación rigurosa:** Mantener log de incidencias y decisiones tomadas
3. **Flexibilidad en calendario:** Buffer de 2-3 días para imprevistos
4. **Priorización clara:** Enfocarse siempre en casos críticos primero
5. **Backup continuo:** Guardar evidencias y datos diariamente

---

## 10. HISTORIAL DE CAMBIOS DEL DOCUMENTO

| **VERSIÓN** | **FECHA** | **AUTOR** | **DESCRIPCIÓN DEL CAMBIO** | **SECCIONES AFECTADAS** |
|------------|----------|----------|---------------------------|------------------------|
| **0.1** | 01/12/2025 | Yazid Acosta | Creación inicial del documento: estructura base, índice, visión general | Todas |
| **0.2** | 02/12/2025 | Yazid Acosta | Agregado: definición de casos de prueba, configuración de equipo, riesgos de calidad | Secciones 2.2, 2.3, 3 |
| **0.3** | 02/12/2025 | Carlos Mayta<br>Jair Porras | Agregado: configuración del ambiente de pruebas (hardware, software, BD, usuarios de prueba) | Sección 6 |
| **0.4** | 03/12/2025 | Yazid Acosta<br>Keila Mateo | Agregado: 55 casos de prueba detallados, priorización de módulos | Sección 7, 8.2 |
| **0.5** | 03/12/2025 | Yazid Acosta | Agregado: calendario de pruebas, criterios de entrada/salida, ciclos de prueba | Secciones 4, 5, 8.4 |
| **0.6** | 03/12/2025 | Equipo completo | Revisión general: corrección de errores tipográficos, ajuste de fechas, validación de casos de prueba | Todas |
| **0.7** | 04/12/2025 | Yazid Acosta | Agregado: plantilla de reporte de defectos, gestión de liberación, versionamiento | Sección 8.2.3, 8.3 |
| **0.8** | 04/12/2025 | Yazid Acosta | Agregado: horario de pruebas, ventanas críticas, disponibilidad de equipo | Sección 8.5 |
| **0.9** | 05/12/2025 | Yazid Acosta | Agregado: riesgos y contingencias (12 riesgos identificados con planes de mitigación) | Sección 9 |
| **1.0** | 06/12/2025 | Yazid Acosta | **Versión final aprobada:** Revisión completa, validación de todos los stakeholders, documento listo para ejecución | Todas |

---

### **Control de aprobaciones:**

| **ROL** | **NOMBRE** | **FIRMA** | **FECHA** |
|---------|-----------|----------|----------|
| QA Lead | Yazid Acosta | ___________________ | 06/12/2025 |
| Dev Backend | Carlos Mayta | ___________________ | 06/12/2025 |
| Dev FullStack | Jair Porras | ___________________ | 06/12/2025 |
| QA Tester | Keila Mateo | ___________________ | 06/12/2025 |
| Product Owner | [Nombre del profesor/cliente] | ___________________ | ___/___/2025 |

---

### **Notas finales:**

- Este documento es un **artefacto vivo** que se actualiza conforme avanza el proyecto
- Cualquier cambio después de v1.0 debe ser aprobado por QA Lead y documentado en esta sección
- Versiones antiguas se archivan en carpeta `/docs/plan_pruebas/versiones_antiguas/`
- Cambios críticos (afectan alcance o calendario) requieren aprobación del Product Owner

---

**FIN DEL PLAN DE PRUEBAS**

---

**Preparado por:** Equipo de QA - Proyecto Clínica-Citas
**Última actualización:** 06 de Diciembre de 2025
**Próxima revisión:** 18 de Diciembre de 2025 (Post-Release)
