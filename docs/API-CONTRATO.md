# Contrato API — microservicio login (WebFlux)

Convenciones generales:

| Aspecto | Valor |
|--------|--------|
| `Content-Type` (cuerpo) | `application/json` |
| Fechas en JSON | ISO-8601 con offset, p. ej. `2026-04-19T15:30:00-05:00` (equivale a `java.time.OffsetDateTime`) |
| JWT en cabecera | `Authorization: Bearer <access_token>` |

**Leyenda JWT**

| Símbolo | Significado |
|---------|-------------|
| **No** | No hace falta enviar JWT (ruta pública o el token va en el cuerpo). |
| **Sí** | Debe ir `Authorization: Bearer …` con access token válido. |
| **Sí + roles** | JWT obligatorio; en el token van `ROLE_ADMIN` / `ROLE_USER` (Spring `hasRole("ADMIN")` comprueba `ROLE_ADMIN`). |

---

## Errores (formato común)

Cuando falla validación, seguridad o negocio, la API suele responder JSON con:

```json
{
  "code": "ERR_…",
  "message": "Texto legible",
  "timestamp": "2026-04-19T15:30:00",
  "details": null
}
```

`details` puede omitirse u omitirse campos nulos según el caso. Los códigos HTTP típicos: `400`, `401`, `403`, `404`, `409`, `500`.

---

## Autenticación (`/api/auth`)

### `POST /api/auth/login`

| JWT | **No** |
|-----|--------|

**Request**

```json
{
  "email": "nuevo@correo.com",
  "password": "SecurePassword1"
}
```

**Response `200 OK`**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9…",
  "refreshToken": "uuid-o-token-opaco",
  "expiresIn": 900
}
```

- `expiresIn`: segundos hasta expiración del access token (valor derivado de la propiedad JWT del servidor).

---

### `POST /api/auth/register`

| JWT | **No** |
|-----|--------|

**Request**

```json
{
  "email": "nuevo@correo.com",
  "password": "SecurePassword1",
  "name": "Juan",
  "lastname": "Pérez",
  "phone": "3001234567",
  "dni": "1020304050",
  "roles": ["user"]
}
```

- `roles`: lista de strings con los nombres del enum `RoleType`: `admin` y `user` (`AuthRestMapper` normaliza con `toLowerCase()` + `RoleType.valueOf`).

**Response `200 OK`** — cuerpo basado en el modelo de usuario (incluye contraseña ya **hasheada** en el objeto devuelto por el caso de uso actual):

```json
{
  "id": 1,
  "email": "nuevo@ejemplo.com",
  "password": "$2a$10$…",
  "name": "Nombre",
  "lastname": "Apellido",
  "phone": "+573001234567",
  "dni": "12345678",
  "isActive": true,
  "createdAt": "2026-04-19T15:30:00-05:00",
  "lastLogin": null,
  "roles": [
    { "id": 1, "name": "admin" }
  ]
}
```

- `roles[].name`: enum serializado como `"admin"` o `"user"` (minúsculas).

---

### `POST /api/auth/revoke`

| JWT | **No** (el token se manda en el cuerpo) |
|-----|----------------------------------------|

**Request**

```json
{
  "token": "access JWT completo o refresh token opaco"
}
```

**Response `200 OK`**

```json
true
```

o

```json
false
```

(Boolean JSON escalar.)

---

### `POST /api/auth/validate`

| JWT | **No** (el token se manda en el cuerpo) |
|-----|----------------------------------------|

**Request**

```json
{
  "token": "access JWT o refresh token opaco"
}
```

**Response `200 OK`**

```json
true
```

o

```json
false
```

---

### `POST /api/auth/logout` (Spring Security)

| JWT | **Sí** (se usa el access token en cabecera para añadirlo a la lista negra) |
|-----|-----------------------------------------------------------------------------|

**Request**

- Cabecera: `Authorization: Bearer <access_token>`
- Cuerpo: vacío (no JSON obligatorio).

**Response `200 OK`**

- Sin cuerpo JSON definido por la app (respuesta completada por el handler de logout).

---

## Usuarios (`/api/users`)

Modelo de usuario en respuestas (salvo donde se indique otro comportamiento):

```json
{
  "id": 1,
  "email": "a@b.com",
  "password": null,
  "name": "…",
  "lastname": "…",
  "phone": "…",
  "dni": "…",
  "isActive": true,
  "createdAt": "2026-04-19T15:30:00-05:00",
  "lastLogin": "2026-04-19T14:00:00-05:00",
  "roles": [ { "id": 1, "name": "admin" } ]
}
```

En flujos que pasan por `toResponseModel`, `password` suele ir ignorado en el mapeo (puede ser `null` u omitirse según serialización).

---

### `GET /api/users`

| JWT | **Sí + ADMIN** (`ROLE_ADMIN`) |
|-----|----------------------|

**Request**

- Sin cuerpo.
- Query: ninguno.

**Response `200 OK`**

- JSON array de objetos usuario (modelo anterior).

```json
[
  { "id": 1, "email": "…", "name": "…", … }
]
```

---

### `GET /api/users/id/{id}`

| JWT | **Sí + USER o ADMIN** |
|-----|------------------------|

**Request**

- Sin cuerpo.
- Path: `id` numérico (Long).

**Response `200 OK`**

- Un objeto usuario.

---

### `GET /api/users/dni/{dni}`

| JWT | **Sí + USER o ADMIN** |
|-----|-----------------------------------|

**Request**

- Sin cuerpo.
- Path: `dni` texto.

**Response `200 OK`**

- Un objeto usuario.

---

### `GET /api/users/search?name={texto}`

| JWT | **Sí + USER o ADMIN** |
|-----|-----------------------------------|

**Request**

- Sin cuerpo.
- Query obligatoria en la práctica: `name` (si falta, el código usa cadena vacía).

Ejemplo: `GET /api/users/search?name=Juan`

**Response `200 OK`**

- JSON array de usuarios que coincidan con el criterio.

```json
[
  { "id": 1, "email": "…", … }
]
```

---

### `PUT /api/users/{id}`

| JWT | **Sí** (cualquier usuario autenticado con token válido; la lógica de “solo mi perfil” no está reforzada solo por configuración) |
|-----|----------------------------------------------------------------------------------------------------------------------------------|

**Request**

```json
{
  "email": "nuevo@ejemplo.com",
  "name": "Nombre",
  "lastname": "Apellido",
  "phone": "…",
  "dni": "…",
  "isActive": true
}
```

- Campos opcionales según reglas de actualización del caso de uso (MapStruct ignora nulos).

**Response `200 OK`**

- Objeto usuario actualizado (mismo esquema que arriba).

---

### `DELETE /api/users/{id}`

| JWT | **Sí + ADMIN** (`ROLE_ADMIN`) |
|-----|----------------------|

**Request**

- Sin cuerpo.
- Path: `id` numérico.

**Response `204 No Content`**

- Sin cuerpo.

---

## Documentación OpenAPI (Swagger UI)

| Ruta | JWT |
|------|-----|
| `GET /swagger`, `/swagger/**`, `GET /api-docs`, `/api-docs/**`, recursos `/webjars/**` | **No** (público en la configuración actual) |

---

## Resumen rápido

| Método | Ruta | JWT |
|--------|------|-----|
| POST | `/api/auth/login` | No |
| POST | `/api/auth/register` | No |
| POST | `/api/auth/revoke` | No (token en body) |
| POST | `/api/auth/validate` | No (token en body) |
| POST | `/api/auth/logout` | Sí (Bearer) |
| GET | `/api/users` | Sí, ADMIN |
| GET | `/api/users/id/{id}` | Sí, USER o ADMIN |
| GET | `/api/users/dni/{dni}` | Sí, USER o ADMIN |
| GET | `/api/users/search` | Sí, USER o ADMIN |
| PUT | `/api/users/{id}` | Sí |
| DELETE | `/api/users/{id}` | Sí, ADMIN |

---

*Documento generado a partir del código del proyecto (routers, handlers, DTOs y `SecurityConfig`). Si cambias reglas de seguridad o DTOs, actualiza este archivo.*
