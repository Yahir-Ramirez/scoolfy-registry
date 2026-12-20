# 📘 Scoolfy Registry Service

Microservicio encargado del **registro y consulta de estudiantes** dentro del ecosistema **Scoolfy**.  
Permite crear estudiantes, asociarlos a usuarios, grados y grupos académicos, y exponer esta información a la plataforma.

Este proyecto sigue una arquitectura **hexagonal (ports & adapters)** para asegurar mantenibilidad, independencia de infraestructura y fácil escalabilidad.

## 🧱 Arquitectura General

El proyecto está organizado en capas siguiendo Clean Architecture:

```
/application
  ├─ command
  ├─ dto
  ├─ port/in
  └─ service
/domain
  ├─ exception
  └─ port/out
/infrastructure
  ├─ config
  ├─ error
  ├─ mapper
  └─ web
/persistence
  ├─ adapter
  ├─ entity
  ├─ mapper
  └─ repository
```

## 🚀 Funcionalidades Actuales

### 1. Registrar un estudiante

**POST `/registry`**

**Body:**

```json
{
  "firstName": "Juan",
  "secondName": "Carlos",
  "firstLastName": "Pérez",
  "secondLastName": "Gómez",
  "idStudent": "12345",
  "email": "juan@example.com",
  "grade": 5,
  "group": 2
}
```

### 2. Obtener todos los estudiantes

**GET `/registry`**

Devuelve una lista con estructura `RegistryStudentRequest`.

## 🔐 Seguridad, migraciones y privacidad

- **Autenticación:** `POST /auth/login` con `{ "username", "password" }` devuelve un JWT (8 h). El resto del API exige `Authorization: Bearer <token>`.
- **Roles:** `ADMIN` accede a todo; `GATE` (portería) solo a `POST /access/check-in`, `POST /access/manual-check-in`, `GET /access/students/search`, `/catalog/**` y `/context/**`.
- **Ingreso único diario:** un estudiante tiene como máximo un ingreso por día. Un segundo intento responde `result: ALREADY_REGISTERED` con la hora del primero.
- **Autorización biométrica:** `POST /registry` exige el objeto `consent`. Ver [docs/PRIVACY.md](docs/PRIVACY.md).
- **Migraciones:** Flyway (`src/main/resources/db/migration`). Hibernate solo valida el esquema (`ddl-auto=validate`).

| Variable | Uso | Valor por defecto (solo desarrollo) |
|---|---|---|
| `JWT_SECRET` | Firma de tokens, 32 bytes o más | valor de desarrollo |
| `JWT_EXPIRATION` | Vigencia del token | `8h` |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos, separados por coma | `http://localhost:4200,...` |
| `SCOOLFY_ADMIN_PASSWORD` | Crea el usuario `admin` si no existe (vacío = no se crea) | `admin123` |
| `SCOOLFY_GATE_PASSWORD` | Crea el usuario `gate` si no existe (vacío = no se crea) | `gate123` |
| `DEFAULT_CAMPUS_ID` | Sede por defecto | `1` |

En producción hay que definir `JWT_SECRET` y cambiar las contraseñas iniciales.

## ⚠️ Manejo de errores global

Incluye manejo para:

- 400 Validaciones
- 400 Dominio
- 409 Conflictos de BD (duplicados)
- 500 Errores inesperados

## 🛠 Requisitos para levantar el proyecto

- Java 17+
- MySQL 8+
- Maven
- Configurar `application.properties`

## ▶️ Ejecución local

```bash
mvn spring-boot:run
```

## Variables de entorno

| Variable | Default | Descripcion |
| --- | --- | --- |
| DEFAULT_CAMPUS_ID | 1 | Id de la sede a la que se asocian nuevos estudiantes. |

## 📦 Tecnologías

- Java 17
- Spring Boot
- JPA / Hibernate
- MapStruct
- MySQL
- Lombok

## 🧩 Próximas mejoras sugeridas

- Paginación
- CRUD completo
- JWT
- Auditoría

## NOTA IMPORTANTE!!!!!

En la raíz del proyecto se encuentra el .sql con la base de datos por si se requiere
ser montada en local. Es MySQL user admin, password roottoor
