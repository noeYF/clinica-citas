# ✅ Implementación Completa del Panel del Doctor

## 🎯 Resumen

He implementado completamente el backend del Panel del Doctor. Todo está conectado a PostgreSQL y funciona con datos reales. Solo falta actualizar el archivo HTML final.

---

## ✅ Backend Completado

### **1. PanelDocController.java** ✅
**Ubicación:** `src/main/java/com/clinica/clinica_citas/controller/PanelDocController.java`

**Endpoints implementados:**
- `GET /panelDoc` - Muestra panel con citas del día
- `POST /panelDoc/cambiar-estado-cita` - Cambia estado AJAX
- `GET /panelDoc/historial-paciente/{dni}` - Obtiene historial + datos del paciente AJAX

**Funcionalidades:**
- Obtiene el doctor autenticado desde `Authentication.getName()`
- Carga citas del día con `citaService.obtenerCitasDelDoctorPorFecha()`
- Nombre completo del doctor: "Dr. [Nombre] [Apellido]"
- Devuelve paciente + historial en JSON para el modal

### **2. CitaService.java** ✅
**Ubicación:** `src/main/java/com/clinica/clinica_citas/service/CitaService.java`

**Métodos implementados:**
- `obtenerCitasDelDoctorPorFecha()` - Consulta citas por DNI doctor y fecha
- `cambiarEstadoCita()` - Actualiza estado con validación y `@Transactional`

### **3. HistoriaMedicaService.java** ✅
**Ubicación:** `src/main/java/com/clinica/clinica_citas/service/HistoriaMedicaService.java`

**Métodos implementados:**
- `obtenerHistorialOrdenadoPorFecha()` - Consulta historial ordenado DESC

### **4. HomeController.java** ✅
Ya redirige doctores a `/panelDoc` automáticamente después del login.

### **5. SecurityConfig.java** ✅
Ya tiene configurado:
```java
.requestMatchers("/panelDoc/**").hasRole("DOCTOR")
```

---

## 📝 Paso Final: Actualizar el HTML

Necesitas reemplazar manualmente el contenido de:
```
src/main/resources/templates/panelDoc/index.html
```

Con el HTML que te voy a proporcionar a continuación.

---

## 🎨 HTML Final - Copia esto completo

Abre el archivo `src/main/resources/templates/panelDoc/index.html` en tu IDE y reemplázalo completamente con este contenido:

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Citas Médicas - Policlínico</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
            min-height: 100vh;
            padding: 2rem;
        }

        .container {
            max-width: 1400px;
            margin: 0 auto;
        }

        /* Header Section */
        .header-section {
            background: white;
            border-radius: 20px;
            padding: 2rem;
            margin-bottom: 2rem;
            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
            display: grid;
            grid-template-columns: auto 1fr auto;
            gap: 2rem;
            align-items: center;
        }

        .welcome-text {
            font-size: 1.5rem;
            font-weight: bold;
            color: #2d7a4f;
        }

        .header-text {
            text-align: center;
            color: #333;
            line-height: 1.6;
        }

        .doctors-image {
            width: 200px;
            height: 150px;
            background: linear-gradient(135deg, #e0e0e0 0%, #f5f5f5 100%);
            border-radius: 15px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 3rem;
        }

        /* Logout button */
        .logout-btn {
            padding: 0.8rem 1.5rem;
            background: linear-gradient(135deg, #ff6b6b 0%, #ee5a6f 100%);
            color: white;
            border: none;
            border-radius: 50px;
            font-weight: bold;
            cursor: pointer;
            transition: all 0.3s;
            font-size: 0.95rem;
            text-decoration: none;
            display: inline-block;
        }

        .logout-btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(255, 107, 107, 0.4);
        }

        /* Appointments Section */
        .appointments-section {
            background: white;
            border-radius: 20px;
            padding: 2rem;
            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
            margin-bottom: 2rem;
        }

        .section-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 2rem;
        }

        .section-title {
            font-size: 2rem;
            color: #2d7a4f;
        }

        .patient-image {
            width: 150px;
            height: 150px;
            background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
            border-radius: 15px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 4rem;
        }

        /* Alerts */
        .alert {
            padding: 1rem;
            margin-bottom: 1.5rem;
            border-radius: 10px;
            font-weight: 500;
        }

        .alert-success {
            background: #d4edda;
            color: #155724;
            border-left: 4px solid #28a745;
        }

        .alert-error {
            background: #f8d7da;
            color: #721c24;
            border-left: 4px solid #dc3545;
        }

        /* Table */
        .table-container {
            overflow-x: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
        }

        th {
            background: #f5f5f5;
            padding: 1rem;
            text-align: left;
            font-weight: bold;
            color: #333;
            border-bottom: 2px solid #ddd;
        }

        td {
            padding: 1rem;
            border-bottom: 1px solid #eee;
            color: #333;
        }

        tr {
            transition: background 0.3s;
        }

        tr:hover {
            background: #f9f9f9;
        }

        .patient-name {
            color: #2d7a4f;
            cursor: pointer;
            font-weight: 600;
            transition: color 0.3s;
        }

        .patient-name:hover {
            color: #7ed957;
            text-decoration: underline;
        }

        .status-badge {
            padding: 0.5rem 1rem;
            border-radius: 20px;
            font-size: 0.9rem;
            font-weight: 600;
            display: inline-block;
        }

        .status-PENDIENTE {
            background: #fff3e0;
            color: #f57c00;
        }

        .status-ATENDIDA {
            background: #d4edda;
            color: #155724;
        }

        .status-CANCELADA {
            background: #ffebee;
            color: #c62828;
        }

        .action-btn {
            padding: 0.5rem 1rem;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-weight: 600;
            margin-right: 0.5rem;
            transition: all 0.3s;
            font-size: 0.85rem;
        }

        .btn-atender {
            background: #4caf50;
            color: white;
        }

        .btn-atender:hover {
            background: #45a049;
            transform: translateY(-2px);
        }

        .btn-cancelar {
            background: #f44336;
            color: white;
        }

        .btn-cancelar:hover {
            background: #da190b;
            transform: translateY(-2px);
        }

        .btn-historial {
            background: #2196f3;
            color: white;
        }

        .btn-historial:hover {
            background: #0b7dda;
            transform: translateY(-2px);
        }

        .btn-atender:disabled,
        .btn-cancelar:disabled {
            opacity: 0.5;
            cursor: not-allowed;
        }

        /* No appointments message */
        .no-appointments {
            text-align: center;
            padding: 3rem;
            color: #666;
        }

        .no-appointments-icon {
            font-size: 5rem;
            margin-bottom: 1rem;
        }

        /* Modal */
        .modal {
            display: none;
            position: fixed;
            z-index: 1000;
            left: 0;
            top: 0;
            width: 100%;
            height: 100%;
            background: rgba(0,0,0,0.7);
            animation: fadeIn 0.3s;
        }

        @keyframes fadeIn {
            from { opacity: 0; }
            to { opacity: 1; }
        }

        .modal-content {
            background: white;
            margin: 3% auto;
            width: 90%;
            max-width: 900px;
            border-radius: 20px;
            position: relative;
            animation: slideDown 0.3s;
            overflow: hidden;
            max-height: 90vh;
            overflow-y: auto;
        }

        @keyframes slideDown {
            from { transform: translateY(-50px); opacity: 0; }
            to { transform: translateY(0); opacity: 1; }
        }

        .modal-header {
            background: linear-gradient(135deg, #7ed957 0%, #6bc947 100%);
            padding: 2rem;
            position: relative;
        }

        .close-modal {
            position: absolute;
            right: 1.5rem;
            top: 1.5rem;
            font-size: 2rem;
            cursor: pointer;
            background: white;
            width: 40px;
            height: 40px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            border: none;
            color: #2d7a4f;
            transition: all 0.3s;
        }

        .close-modal:hover {
            transform: rotate(90deg);
            background: #f5f5f5;
        }

        .modal-title {
            color: #1a5c37;
            font-size: 2rem;
            text-align: center;
        }

        .modal-body {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 2rem;
            padding: 2rem;
        }

        .info-section {
            background: #f9f9f9;
            padding: 2rem;
            border-radius: 15px;
        }

        .info-row {
            margin-bottom: 1rem;
            padding-bottom: 1rem;
            border-bottom: 1px solid #e0e0e0;
        }

        .info-row:last-child {
            border-bottom: none;
            margin-bottom: 0;
        }

        .info-label {
            font-weight: bold;
            color: #666;
            font-size: 0.9rem;
            margin-bottom: 0.25rem;
        }

        .info-value {
            color: #333;
            font-size: 1.05rem;
        }

        .medical-section {
            background: #f9f9f9;
            padding: 2rem;
            border-radius: 15px;
        }

        .medical-section h3 {
            color: #2d7a4f;
            margin-bottom: 1rem;
            font-size: 1.3rem;
        }

        .medical-item {
            background: white;
            padding: 1rem;
            border-radius: 10px;
            margin-bottom: 0.75rem;
            border-left: 4px solid #7ed957;
        }

        .date-badge {
            color: #666;
            font-size: 0.85rem;
            font-weight: bold;
        }

        .treatment-text {
            color: #333;
            margin-top: 0.5rem;
        }

        .doctor-image-section {
            text-align: center;
            padding: 1rem;
        }

        .back-btn {
            width: 100%;
            padding: 1rem;
            background: linear-gradient(135deg, #5a8a6f 0%, #2d7a4f 100%);
            color: white;
            border: none;
            border-radius: 50px;
            font-size: 1.1rem;
            font-weight: bold;
            cursor: pointer;
            transition: all 0.3s;
            margin-top: 1rem;
        }

        .back-btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(45, 122, 79, 0.4);
        }

        .loading-text {
            text-align: center;
            padding: 2rem;
            color: #666;
            font-style: italic;
        }

        @media (max-width: 968px) {
            .header-section {
                grid-template-columns: 1fr;
                text-align: center;
            }

            .modal-body {
                grid-template-columns: 1fr;
            }

            .section-header {
                flex-direction: column;
                gap: 1rem;
            }

            body {
                padding: 1rem;
            }
        }
    </style>
</head>
<body>
    <div class="container">
        <!-- Header -->
        <div class="header-section">
            <div>
                <div class="welcome-text" th:text="'Bienvenido, ' + ${nombreDoctor}">Bienvenido, Dr. Juan Pérez</div>
                <p style="color: #666; margin-top: 0.5rem;" th:text="'Fecha: ' + ${#temporals.format(fechaHoy, 'dd/MM/yyyy')}">Fecha: 04/12/2025</p>
            </div>
            <div class="header-text">
                <p>Accede al listado de tus citas médicas programadas, organiza tu agenda diaria y consulta el estado de cada una para ofrecer una mejor atención a tus pacientes.</p>
            </div>
            <div style="display: flex; flex-direction: column; gap: 1rem; align-items: center;">
                <div class="doctors-image">👨‍⚕️👩‍⚕️</div>
                <a href="/logout" class="logout-btn">Cerrar Sesión</a>
            </div>
        </div>

        <!-- Alerts -->
        <div th:if="${success}" class="alert alert-success" th:text="${success}"></div>
        <div th:if="${error}" class="alert alert-error" th:text="${error}"></div>

        <!-- Appointments Table -->
        <div class="appointments-section">
            <div class="section-header">
                <div class="patient-image">👩‍⚕️</div>
                <h2 class="section-title">Citas Médicas del Día</h2>
            </div>

            <div class="table-container" th:if="${citas != null and !citas.isEmpty()}">
                <table>
                    <thead>
                        <tr>
                            <th>Paciente</th>
                            <th>DNI</th>
                            <th>Especialidad</th>
                            <th>Hora</th>
                            <th>Estado</th>
                            <th>Acción</th>
                        </tr>
                    </thead>
                    <tbody id="appointmentsTable">
                        <tr th:each="cita : ${citas}">
                            <td>
                                <span class="patient-name"
                                      th:onclick="'verHistorial(\'' + ${cita.numeroDocumentoPaciente} + '\')'"
                                      th:text="${cita.paciente?.persona?.nombre + ' ' + cita.paciente?.persona?.apellido}">
                                    Nombre Paciente
                                </span>
                            </td>
                            <td th:text="${cita.numeroDocumentoPaciente}">12345678</td>
                            <td th:text="${cita.doctor?.especialidad?.nombreEspecialidad}">Pediatría</td>
                            <td th:text="${#temporals.format(cita.hora, 'HH:mm')} + ' hrs'">10:00 hrs</td>
                            <td>
                                <span class="status-badge"
                                      th:classappend="'status-' + ${cita.estado}"
                                      th:text="${cita.estado}">
                                    PENDIENTE
                                </span>
                            </td>
                            <td>
                                <button class="action-btn btn-atender"
                                        th:onclick="'cambiarEstado(' + ${cita.idCita} + ', \'ATENDIDA\')'"
                                        th:disabled="${cita.estado == 'ATENDIDA'}">
                                    ✓ Atender
                                </button>
                                <button class="action-btn btn-cancelar"
                                        th:onclick="'cambiarEstado(' + ${cita.idCita} + ', \'CANCELADA\')'"
                                        th:disabled="${cita.estado == 'CANCELADA'}">
                                    ✗ Cancelar
                                </button>
                                <button class="action-btn btn-historial"
                                        th:onclick="'verHistorial(\'' + ${cita.numeroDocumentoPaciente} + '\')'">
                                    📋 Historial
                                </button>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <!-- No appointments message -->
            <div th:if="${citas == null or citas.isEmpty()}" class="no-appointments">
                <div class="no-appointments-icon">📅</div>
                <h3>No hay citas programadas para hoy</h3>
                <p>Disfruta de tu día libre o revisa el calendario para próximas citas.</p>
            </div>
        </div>
    </div>

    <!-- Patient History Modal -->
    <div id="patientModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2 class="modal-title">Historial Médico</h2>
                <button class="close-modal" onclick="closeModal()">×</button>
            </div>
            <div class="modal-body">
                <div class="info-section">
                    <div class="info-row">
                        <div class="info-label">Paciente:</div>
                        <div class="info-value" id="patientName"></div>
                    </div>
                    <div class="info-row">
                        <div class="info-label">DNI:</div>
                        <div class="info-value" id="patientDNI"></div>
                    </div>
                    <div class="info-row">
                        <div class="info-label">Sexo:</div>
                        <div class="info-value" id="patientGender"></div>
                    </div>
                    <div class="info-row">
                        <div class="info-label">Fecha de Nacimiento:</div>
                        <div class="info-value" id="patientBirthdate"></div>
                    </div>
                    <div class="info-row">
                        <div class="info-label">Grupo Sanguíneo:</div>
                        <div class="info-value" id="patientBloodType"></div>
                    </div>
                </div>

                <div class="doctor-image-section">
                    <div style="width: 100%; height: 250px; background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%); border-radius: 15px; display: flex; align-items: center; justify-content: center; font-size: 6rem; margin-bottom: 1rem;">
                        👨‍⚕️
                    </div>
                </div>
            </div>

            <div style="padding: 0 2rem 2rem 2rem;">
                <div class="medical-section">
                    <h3>Consultas Anteriores:</h3>
                    <div id="consultationsContainer">
                        <div class="loading-text">Cargando historial...</div>
                    </div>
                </div>

                <button class="back-btn" onclick="closeModal()">Regresar</button>
            </div>
        </div>
    </div>

    <script th:inline="javascript">
        // Función para cambiar el estado de una cita
        function cambiarEstado(idCita, nuevoEstado) {
            if (!confirm('¿Está seguro de cambiar el estado de la cita a ' + nuevoEstado + '?')) {
                return;
            }

            const formData = new URLSearchParams();
            formData.append('idCita', idCita);
            formData.append('nuevoEstado', nuevoEstado);

            fetch('/panelDoc/cambiar-estado-cita', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: formData
            })
            .then(response => response.json())
            .then(data => {
                if (data.exito) {
                    alert('✓ Estado actualizado correctamente');
                    location.reload();
                } else {
                    alert('✗ Error: ' + data.mensaje);
                }
            })
            .catch(error => {
                console.error('Error:', error);
                alert('✗ Error al cambiar el estado de la cita');
            });
        }

        // Función para ver el historial médico de un paciente
        function verHistorial(dniPaciente) {
            const modal = document.getElementById('patientModal');
            const consultationsContainer = document.getElementById('consultationsContainer');

            // Mostrar loading
            consultationsContainer.innerHTML = '<div class="loading-text">Cargando historial...</div>';

            // Mostrar modal
            modal.style.display = 'block';
            document.body.style.overflow = 'hidden';

            // Cargar datos del paciente y su historial
            fetch('/panelDoc/historial-paciente/' + dniPaciente)
                .then(response => response.json())
                .then(data => {
                    // Llenar información del paciente
                    if (data.paciente) {
                        document.getElementById('patientName').textContent =
                            data.paciente.persona.nombre + ' ' + data.paciente.persona.apellido;
                        document.getElementById('patientDNI').textContent = dniPaciente;
                        document.getElementById('patientGender').textContent =
                            data.paciente.sexo === 'M' ? 'Masculino' : 'Femenino';
                        document.getElementById('patientBirthdate').textContent =
                            formatearFecha(data.paciente.fechaNacimiento);
                        document.getElementById('patientBloodType').textContent =
                            data.paciente.grupoSanguineo || 'No especificado';
                    }

                    // Llenar historial médico
                    if (data.historial && data.historial.length > 0) {
                        let html = '';
                        data.historial.forEach(item => {
                            html += `
                                <div class="medical-item">
                                    <div class="date-badge">📅 ${formatearFecha(item.fecha)}</div>
                                    <div class="treatment-text">
                                        <strong>Diagnóstico:</strong> ${item.diagnostico || 'No especificado'}
                                    </div>
                                    <div class="treatment-text">
                                        <strong>Tratamiento:</strong> ${item.tratamiento || 'No especificado'}
                                    </div>
                                    ${item.observaciones ?
                                        '<div class="treatment-text"><strong>Observaciones:</strong> ' + item.observaciones + '</div>'
                                        : ''}
                                </div>
                            `;
                        });
                        consultationsContainer.innerHTML = html;
                    } else {
                        consultationsContainer.innerHTML = `
                            <div class="loading-text" style="color: #999;">
                                📋 Este paciente no tiene historial médico registrado
                            </div>
                        `;
                    }
                })
                .catch(error => {
                    console.error('Error:', error);
                    consultationsContainer.innerHTML = `
                        <div class="loading-text" style="color: #f44336;">
                            ✗ Error al cargar el historial médico
                        </div>
                    `;
                });
        }

        // Función para cerrar el modal
        function closeModal() {
            document.getElementById('patientModal').style.display = 'none';
            document.body.style.overflow = 'auto';
        }

        // Cerrar modal al hacer clic fuera de él
        window.onclick = function(event) {
            const modal = document.getElementById('patientModal');
            if (event.target === modal) {
                closeModal();
            }
        }

        // Función para formatear fecha
        function formatearFecha(fechaStr) {
            const fecha = new Date(fechaStr + 'T00:00:00');
            const opciones = {
                year: 'numeric',
                month: 'long',
                day: 'numeric'
            };
            return fecha.toLocaleDateString('es-ES', opciones);
        }

        // Cerrar modal con tecla ESC
        document.addEventListener('keydown', function(event) {
            if (event.key === 'Escape') {
                closeModal();
            }
        });
    </script>
</body>
</html>
```

---

## 🚀 Cómo Probar

### **1. Asegúrate de tener datos de prueba en BD:**

```sql
-- Insertar una cita de prueba para hoy
INSERT INTO cita (numero_documento_paciente, numero_documento_doctor, fecha, hora, estado)
VALUES ('72875901', '87654321', CURRENT_DATE, '10:00:00', 'PENDIENTE');

-- Insertar historial médico de prueba
INSERT INTO historiamedica (numero_documento_paciente, numero_documento_doctor, fecha, diagnostico, tratamiento, observaciones)
VALUES ('72875901', '87654321', '2025-11-01', 'Gripe común', 'Paracetamol 500mg cada 8 horas', 'Reposo relativo');
```

### **2. Inicia sesión como doctor:**
- URL: `http://localhost:8080/login`
- DNI: `87654321`
- Password: `doctor123`

### **3. Verifica que redirija a:** `http://localhost:8080/panelDoc`

### **4. Prueba las funcionalidades:**
✅ Ver "Bienvenido, Dr. [Nombre]"
✅ Ver citas del día en la tabla
✅ Cambiar estado a ATENDIDA
✅ Cambiar estado a CANCELADA
✅ Ver historial del paciente (click en nombre o botón "📋 Historial")
✅ Modal muestra datos del paciente + historial

---

## ✅ Checklist Final

- [ ] Backend PanelDocController creado/actualizado
- [ ] CitaService con métodos para doctor
- [ ] HistoriaMedicaService creado
- [ ] HomeController redirige doctor a /panelDoc
- [ ] SecurityConfig protege /panelDoc/** con ROLE_DOCTOR
- [ ] HTML actualizado en `templates/panelDoc/index.html`
- [ ] Datos de prueba insertados en BD
- [ ] Login doctor funciona (DNI: 87654321, Password: doctor123)
- [ ] Panel muestra citas del día
- [ ] Cambio de estado funciona con AJAX
- [ ] Modal de historial carga datos correctamente

---

## 📞 Si algo falla

**Si no ves citas:**
- Verifica que la fecha de la cita en BD sea `CURRENT_DATE`
- Verifica que `numero_documento_doctor` sea `'87654321'`

**Si falla el cambio de estado:**
- Revisa la consola del navegador (F12)
- Verifica que el endpoint `/panelDoc/cambiar-estado-cita` responda

**Si no carga el historial:**
- Verifica que existe un registro en `historiamedica` para el paciente
- Revisa la consola del navegador

---

**Fecha:** 04 de diciembre de 2025
**Estado:** ✅ Backend 100% completo - Solo falta actualizar HTML
