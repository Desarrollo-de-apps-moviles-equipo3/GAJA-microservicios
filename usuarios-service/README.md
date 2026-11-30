# usuarios-service

Microservicio de usuarios, perfiles, roles y sesiones de GAJA. Spring Boot 3.3 + Java 17 + Supabase (PostgreSQL), puerto **8081**.

## Cómo levantarlo

1. En Supabase (SQL Editor) ejecuta una vez `sql/schema.sql` para crear el esquema `usuarios`.
2. Define las variables de entorno (las mismas de los otros servicios): `SUPABASE_DB_URL` (debe empezar con `jdbc:postgresql://`), `SUPABASE_DB_USER`, `SUPABASE_DB_PASSWORD`. Opcional: `DB_SCHEMA` (por defecto `usuarios`).
3. Ejecuta `UsuariosApplication`. La primera vez crea las tablas y carga los usuarios de prueba (contraseña de todos: `12345`).

Pruebas (no usan Supabase, corren sobre H2): `mvn test`.

## Perfiles y estados

Un perfil nace `PENDIENTE` (registro público) o `APROBADO` (lo crea el administrador). El administrador puede aprobar un perfil pendiente con el rol que elija o rechazarlo con un motivo. También puede desactivar un perfil aprobado con un motivo y reactivar un perfil desactivado. Solo un perfil `APROBADO` puede iniciar sesión.

Roles: `Cadete`, `Oficial`, `Oficial de semana`, `Institución externa`, `Administrador`. El registro público no permite crear administradores.

## Endpoints (`/api/usuarios`)

| Método | Ruta | Qué hace |
| --- | --- | --- |
| POST | `/login` | Valida correo y contraseña, registra la sesión y devuelve el JWT con el rol de la cuenta. Responde 401 si las credenciales no coinciden y 403 si el perfil está pendiente, rechazado o desactivado. |
| POST | `/registro` | Registro público, devuelve 201 y un perfil `PENDIENTE`. Envía `email`, `password`, `nombre` y `rol`. `telefono` es opcional. `institucion` es obligatorio para `Institución externa`. |
| POST | `/` | El administrador crea un usuario, queda `APROBADO` |
| GET | `/?estado=&rol=` | Lista, con filtros opcionales |
| GET | `/por-correo?email=` | Perfil de la persona con ese correo (la app lo usa con el correo de la sesión) |
| GET | `/{id}` | Un perfil |
| PUT | `/{id}` | Edita nombre, teléfono, institución y notificaciones |
| PATCH | `/{id}/preferencias` | Guarda las cuatro preferencias de notificación del perfil con `notifReservas`, `notifAlertas`, `notifCorreo` y `notifRecordatorios` (booleanos). Requiere el JWT de la cuenta o de un administrador. |
| PATCH | `/{id}/password` | Cambia la contraseña (pide la actual) |
| PATCH | `/{id}/aprobar` | Aprueba un perfil pendiente. Envía `{"rol":"Oficial"}` para asignar un rol. Si omites el cuerpo, conserva el rol solicitado. Un perfil aprobado como `Institución externa` debe tener una institución registrada. |
| PATCH | `/{id}/rechazar` | Rechaza un perfil pendiente. Requiere `{"motivo":"Datos incompletos"}` y devuelve `motivoRechazo`. |
| PATCH | `/{id}/desactivar` | Desactiva un perfil aprobado. Requiere `{"motivo":"Cambio de autorización"}`, devuelve `motivoDesactivacion` y revoca las sesiones del usuario en este servicio. |
| PATCH | `/{id}/activar` | Reactiva un perfil desactivado y limpia `motivoDesactivacion`. |
| GET | `/{id}/sesiones` | Registro de sesiones, la más reciente primero |
| DELETE | `/{id}` | Elimina el usuario y sus sesiones |

Para A4, envía el JWT de un administrador como `Authorization: Bearer <token>` al listar o gestionar perfiles. Usa `GET /api/usuarios?estado=PENDIENTE` para las solicitudes y `GET /api/usuarios?rol=Instituci%C3%B3n%20externa` para los perfiles externos. Puedes combinar ambos filtros. Los motivos admiten de 1 a 200 caracteres y deben contener texto. Una transición incompatible con el estado actual devuelve 409.

Los errores salen como `{"error": "mensaje"}`. Las contraseñas se guardan con hash BCrypt y nunca se devuelven.

## Usuarios de prueba (contraseña `12345`)

| Correo | Rol | Estado |
| --- | --- | --- |
| admin@gaja.cl | Administrador | APROBADO |
| cadete@gaja.cl | Cadete | APROBADO |
| oficial@gaja.cl | Oficial | APROBADO |
| oficial.semana@gaja.cl | Oficial de semana | APROBADO |
| externo@gaja.cl | Institución externa | APROBADO |
| cadete.nuevo@gaja.cl | Cadete | PENDIENTE |
| externo.nuevo@gaja.cl | Institución externa | PENDIENTE |
| cadete.rechazado@gaja.cl | Cadete | RECHAZADO |
| oficial.baja@gaja.cl | Oficial | DESACTIVADO |


## Solicitudes de soporte

Todas las rutas de soporte requieren el JWT de la sesión. La cuenta que crea una solicitud se toma del token.

| Método y ruta | Acceso y resultado |
| --- | --- |
| `POST /api/soporte` | Crea una solicitud `NUEVA`. Recibe `{"asunto":"Actualizar mi perfil","categoria":"Mi cuenta","descripcion":"Necesito ayuda"}`. |
| `GET /api/soporte/mias` | Devuelve las solicitudes de la cuenta del token, incluida la respuesta del administrador. |
| `GET /api/soporte` | El administrador lista las solicitudes. |
| `PATCH /api/soporte/{id}/respuesta` | El administrador guarda `{"respuesta":"Mensaje para el usuario"}` y la solicitud pasa a `EN_REVISION`. |
| `PATCH /api/soporte/{id}/resolver` | El administrador cierra una solicitud que ya tiene respuesta. |

La respuesta contiene `id`, `correo`, `asunto`, `categoria`, `descripcion`, `reservaId`, `estado`, `respuesta` y `creadaEn`. Las categorías son Reservas, Mi cuenta, Notificaciones, Una cancha o espacio y Otro. `reservaId` es una referencia opcional indicada por la cuenta solicitante. Una solicitud resuelta conserva su última respuesta.
