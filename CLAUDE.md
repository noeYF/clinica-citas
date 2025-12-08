# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot 3.5.6 web application for a medical clinic appointment system (clinica-citas), built with Java 21. It uses:
- Spring Security for role-based authentication
- Spring Data JPA with PostgreSQL database
- Thymeleaf for server-side rendering
- Lombok for reducing boilerplate code
- Maven for build management

## Build and Run Commands

Build the project:
```bash
./mvnw clean install
```

Run the application:
```bash
./mvnw spring-boot:run
```

Run tests:
```bash
./mvnw test
```

Run a single test class:
```bash
./mvnw test -Dtest=ClassName
```

Package the application:
```bash
./mvnw package
```

## Database Configuration

The application connects to PostgreSQL database `clinica_bd` on localhost:5432. Configuration is in [src/main/resources/application.properties](src/main/resources/application.properties).

Database schema is managed externally (`spring.jpa.hibernate.ddl-auto=none`). The application expects the following tables to exist:
- `persona` - Base personal information (PK: numero_documento)
- `login` - Authentication credentials (PK: numero_documento, FK: id_rol)
- `paciente` - Patient-specific data (PK: numero_documento, FK to persona)
- `rol` - User roles (PK: id_rol)

## Architecture

### Authentication and Authorization

The application uses a document number-based authentication system (DNI):
- Users log in with their document number (not email/username)
- Passwords are hashed with BCrypt
- Three roles exist: ADMIN, DOCTOR, and PACIENTE
- After successful login, users are redirected to role-specific panels via [HomeController.redirectByRole](src/main/java/com/clinica/clinica_citas/controller/HomeController.java:11)

**Important**: The `Login` entity stores passwords in a `contrasena` field (max 60 chars for BCrypt hashes) and links to `Rol` via `id_rol`. The `CustomUserDetailsService` loads users by document number and converts role names by stripping the "ROLE_" prefix that Spring Security requires.

### Security Configuration

[SecurityConfig.java](src/main/java/com/clinica/clinica_citas/config/SecurityConfig.java) defines:
- Public endpoints: `/login`, `/register`, `/register/**`, static resources
- Role-based access:
  - `/panelAdmin/**` requires ROLE_ADMIN
  - `/panelDoc/**` requires ROLE_DOCTOR
  - `/panelPac/**` requires ROLE_PACIENTE
- CSRF is disabled
- Form-based login with custom login page at `/login`
- Success redirect to `/redirectByRole` which routes users based on their role

### Entity Relationships

**Persona** (base entity):
- Stores core personal information
- PK: `numero_documento`
- Contains: tipo_documento, nombre, apellido, celular, direccion, correo

**Login** (authentication):
- Links to Persona via `numero_documento`
- Contains hashed password (`contrasena`) and role reference (`id_rol`)
- `@ManyToOne` relationship to `Rol` (fetch role details)

**Paciente** (patient):
- Links to Persona via `numero_documento`
- `@OneToOne` relationship with cascade operations and orphan removal
- Contains: estado (NUEVO/VIEJO/PENDIENTE_VERIFICACION), fecha_nacimiento, sexo (M/F), grupo_sanguineo
- Note: Uses `insertable=false, updatable=false` to prevent conflicts with PK

**Rol** (roles):
- Simple lookup table for role names
- Role names should start with "ROLE_" prefix (e.g., "ROLE_ADMIN", "ROLE_DOCTOR", "ROLE_PACIENTE")

### Registration Flow

[RegisterController](src/main/java/com/clinica/clinica_citas/controller/RegisterController.java) handles patient self-registration:
1. Validates input (nombre, apellido required; email contains @; password min 6 chars)
2. Checks if DNI already exists
3. Creates three entities in order: Persona → Login → Paciente
4. Hardcoded: new registrations get `id_rol = 3` (PACIENTE role) and `estado = "NUEVO"`
5. Uses constructor injection for dependencies (no @Autowired on fields)

### Controller Structure

Controllers are organized by user role:
- `AuthController` - Handles login page
- `HomeController` - Routes users to role-specific panels
- `RegisterController` - Patient registration
- `PanelAdminController` - Admin panel operations
- `PanelDocController` - Doctor panel operations
- `PanelPacController` - Patient panel operations
- `AdminPacienteController` - Admin operations for managing patients
- `PacientePerfilController` - Patient profile management

### Template Organization

Thymeleaf templates are organized by role in [src/main/resources/templates](src/main/resources/templates):
- `login.html`, `home.html`, `layout.html` - Common pages
- `panelAdmin/` - Admin-specific views (index, pacientes, citas, gestion, reportes)
- `panelDoc/` - Doctor-specific views
- `panelPac/` - Patient-specific views

## Common Patterns

### Validation
The project uses Apache Commons Lang3 for validation:
- `StringUtils.isBlank()` - Check for null/empty/whitespace
- `StringUtils.contains()` - Simple string contains check
- `StringUtils.length()` - Safe length check
- Always `trim()` user input before saving

### Password Encoding
Always use `BCryptPasswordEncoder` (injected bean) to hash passwords before saving to database. Never store plain text passwords.

### Flash Attributes
Controllers use `RedirectAttributes.addFlashAttribute()` to pass error/success messages between redirects:
```java
redirectAttrs.addFlashAttribute("error", "Error message");
redirectAttrs.addFlashAttribute("success", "Success message");
```

## Important Notes

- The application uses `numero_documento` (document number) as the primary identifier across all entities, not auto-generated IDs
- Database credentials are currently hardcoded in application.properties - consider using environment variables for production
- Role names in the database must include the "ROLE_" prefix (e.g., "ROLE_ADMIN") as Spring Security requires it
- The CustomUserDetailsService strips the "ROLE_" prefix when building UserDetails (line 37), so ensure database values include it
- Patient entities have a OneToOne cascade relationship with Persona - deleting a Paciente will delete the associated Persona
