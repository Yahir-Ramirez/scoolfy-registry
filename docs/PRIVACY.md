# Tratamiento de datos biométricos en Scoolfy

Este documento describe cómo Scoolfy trata la huella dactilar de los estudiantes para el control de ingreso, y qué controles técnicos aplica el sistema para cumplir la Ley 1581 de 2012 y el Decreto 1377 de 2013 (compilado en el Decreto 1074 de 2015). No reemplaza la política de tratamiento de datos de la institución: la complementa y debe revisarla quien tenga a cargo la protección de datos en el colegio.

> Los campos marcados como **[completar]** dependen de cada institución.

## 1. Responsable del tratamiento

- Institución: **[completar]** (nombre y NIT)
- Dirección y teléfono: **[completar]**
- Canal para consultas y reclamos: **[completar]** (correo o dependencia)
- Versión vigente de la política de tratamiento: **[completar]**. Esta versión se guarda en cada autorización (`POLICY_VERSION`).

## 2. Qué datos se tratan

| Dato | Dónde se guarda | Para qué |
|---|---|---|
| Plantilla de huella (minucias, no la imagen) de 3 dedos | `fingerprint.TEMPLATE` | Identificar al estudiante en la portería |
| Imagen de cada muestra | `fingerprint.TEMPLATE_IMAGE` (opcional) | Reprocesar plantillas si cambia el algoritmo |
| Registro de ingreso: fecha, hora, sede, puntualidad, método | `access_log` | Control de asistencia |
| Decisión del acudiente sobre la huella | `biometric_consent` | Prueba de la autorización (Decreto 1377, art. 8) |

La huella es un **dato sensible** (Ley 1581, art. 5). Los estudiantes son en su mayoría **menores de edad** (art. 7), así que decide su representante legal.

## 3. Finalidad

Únicamente el registro de ingreso de los estudiantes a la sede. La huella no se usa para otros fines, no se comparte con terceros y no se cruza con otras bases.

## 4. Autorización

- La autorización es **previa, expresa e informada**. Antes de capturar cualquier huella, el wizard de registro pide la decisión del representante legal: nombre, documento, parentesco, medio (papel o digital) y número del formato firmado cuando es en papel.
- Autorizar es **opcional**. El sistema obliga a registrar una decisión, pero acepta "no autoriza":
  - El estudiante se registra **sin huellas**.
  - Su ingreso lo registra el portero de forma manual (`POST /access/manual-check-in`) con el motivo `SIN_AUTORIZACION_BIOMETRICA`.
- Control técnico: `POST /registry` responde **422 `CONSENT_REQUIRED`** si falta la decisión o si llegan huellas sin autorización. `PUT /registry/{id}` solo reemplaza huellas cuando hay una autorización vigente.
- Cada decisión queda en `biometric_consent` con quién la registró (`RECORDED_BY`) y cuándo (`DECIDED_AT`). Las decisiones anteriores se conservan como historial.

## 5. Revocación y supresión

- El representante legal puede revocar la autorización en cualquier momento.
- Un administrador la aplica con `DELETE /registry/{id}/biometrics`:
  - borra todas las huellas del estudiante;
  - conserva al estudiante y su historial de asistencia;
  - marca la autorización como revocada (`REVOKED_AT`, `REVOKED_BY`).
- Desde ese momento el lector no lo reconoce y su ingreso pasa a ser manual.
- Para que vuelva a usar la huella se registra una nueva autorización (`POST /registry/{id}/consent`) y se capturan las huellas otra vez.
- Si el estudiante se elimina (`DELETE /registry/{id}`), se borran también sus huellas, ingresos y autorizaciones.

## 6. Conservación

- Huellas: mientras el estudiante esté matriculado y la autorización siga vigente. Al retiro del estudiante, o al cierre del año lectivo si no renueva matrícula, deben eliminarse. **[completar: plazo concreto definido por la institución]**
- Registros de ingreso y autorizaciones: **[completar]** según las tablas de retención documental de la institución.

## 7. Quién accede

| Rol | Acceso |
|---|---|
| ADMIN | Registro de estudiantes, huellas, autorizaciones, asistencia y revocación |
| GATE (portería) | Solo check-in por huella, registro manual y búsqueda de estudiantes (nombre, grado, grupo y últimos 4 dígitos del documento) |

El acceso exige iniciar sesión (JWT con vigencia de 8 horas). Los roles se validan en el backend, no solo en la interfaz.

## 8. Medidas de seguridad

- Autenticación con contraseña cifrada (BCrypt) y token firmado (HS256) con un secreto que se configura por variable de entorno (`JWT_SECRET`).
- CORS restringido a los orígenes configurados (`CORS_ALLOWED_ORIGINS`).
- El check-in por huella compara plantillas; la imagen capturada en portería no se guarda.
- Cada ingreso manual registra el usuario del portero y el motivo, y se puede auditar filtrando `GET /access/logs?method=MANUAL`.
- Pendiente: cifrado en reposo de la base de datos y copias de seguridad cifradas (depende del despliegue).

## 9. Derechos del titular

El titular o su representante puede conocer, actualizar y rectificar sus datos, pedir prueba de la autorización, ser informado del uso dado a sus datos, revocar la autorización, pedir la supresión y presentar quejas ante la Superintendencia de Industria y Comercio (Ley 1581, art. 8). Las solicitudes se reciben por el canal indicado en la sección 1.
