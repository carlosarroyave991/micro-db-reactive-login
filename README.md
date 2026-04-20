# Microservicio Login (reactive)

Aplicación **Spring Boot 4** con **Spring WebFlux**, **Spring Security**, **JWT**, **R2DBC (PostgreSQL)** y **OpenAPI (Swagger)**. Expone una API REST para registro, autenticación, validación de tokens y gestión básica de usuarios.

## Contenido del repositorio

| Área | Descripción |
|------|-------------|
| **Dominio / aplicación** | Casos de uso de auth y usuarios, validaciones, modelos. |
| **Driver (REST)** | Routers WebFlux, handlers, DTOs, seguridad JWT, CORS. |
| **Driven (R2DBC)** | Entidades, repositorios reactivos, pool PostgreSQL. |
| **Driven (Feign)** | Cliente OpenFeign (core) en `infraestructure.driven.feign` hacia `POST /api/auth/validate` (ver `docs/FEIGN-LOGIN.md`). |

## Mensajería

**En la versión actual del código no hay mensajería asíncrona** (no se integra Kafka, RabbitMQ, JMS ni Spring Cloud Stream). La comunicación con otros sistemas es **síncrona sobre HTTP**:

- **Consumidores** llaman a este microservicio mediante **REST** (por ejemplo validar un token con `POST /api/auth/validate`).
- Opcionalmente pueden usar el **cliente Feign** publicado en el artefacto (`LoginAuthFeignClient`) para invocar ese endpoint sin montar `WebClient` a mano.

Si en el futuro se añaden colas o eventos, conviene documentar aquí los topics/colas, el formato del mensaje y el ciclo de vida (publicación, reintentos, idempotencia).

## Requisitos

- **Java 21**
- **Maven 3.9+**
- **PostgreSQL** accesible con esquema/base configurados según variables de entorno
- Archivo **`.env`** (opcional pero recomendado): Spring lo importa con `spring.config.import=optional:file:.env[.properties]`

## Configuración

Variables típicas (ver también `.env` de ejemplo en el repo):

| Variable | Uso |
|----------|-----|
| `SERVER_PORT` | Puerto HTTP del servicio |
| `URL_BASE` | URL base usada por el cliente Feign interno (`login.feign.base-url`) |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_SCHEMA`, `DB_USERNAME`, `DB_PASSWORD` | Conexión R2DBC PostgreSQL |
| `JWT_SECRET_KEY` | Secreto HS256 (longitud adecuada para producción) |
| `JWT_EXPIRATION` | Vida del access token (ms) |
| `JWT_REFRESH_TOKEN` | Vida del refresh token almacenado (ms) |

En `application.properties`:

- **`spring.sql.init.mode`**: si lo activas en `always`, al arranque se ejecuta `schema.sql` (DDL + datos semilla). En entornos ya migrados puedes usar `never` o gestionar el esquema aparte.
- **`login.feign.enabled`**: `true` crea el bean Feign; en tests suele ir en `false` (perfil `test`).

## Uso en desarrollo

```bash
# Asegúrate de tener PostgreSQL levantado y .env configurado
mvn spring-boot:run
```

Empaquetado y ejecución del JAR:

```bash
mvn clean package -DskipTests
java -jar target/login-0.0.1-SNAPSHOT.jar
```

Documentación interactiva:

- **Swagger UI:** `http://localhost:<puerto>/swagger`
- **OpenAPI JSON:** `http://localhost:<puerto>/api-docs`

Contrato detallado de requests/responses y rutas que exigen JWT: **`docs/API-CONTRATO.md`**.

Cliente Feign hacia validación de token: **`docs/FEIGN-LOGIN.md`**.

## Pruebas

```bash
mvn test
```

El perfil `test` desactiva la inicialización SQL contra PostgreSQL y el bean Feign para que el contexto de Spring arranque sin base real.

## Despliegue

### JAR

Misma imagen que desarrollo: empaquetar con `mvn clean package` y ejecutar el JAR con las **variables de entorno** de base de datos y JWT definidas en el runtime (no commitear secretos reales).

### Docker

Existe un **`Dockerfile`** multi-stage que compila con Maven y ejecuta el JAR sobre **Eclipse Temurin 21**. Ejemplo:

```bash
docker build -t login-service:local .
docker run --rm -p 8080:8080 \
  -e PORT=8080 \
  -e DB_HOST=host.docker.internal \
  -e DB_PORT=5432 \
  -e DB_NAME=seti \
  -e DB_SCHEMA=security \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=*** \
  -e JWT_SECRET_KEY=*** \
  -e JWT_EXPIRATION=86400000 \
  -e JWT_REFRESH_TOKEN=604800000 \
  -e URL_BASE=http://localhost:8080 \
  login-service:local
```

Ajusta `DB_HOST` si el contenedor debe alcanzar PostgreSQL en otra red o servicio (`docker compose`, Kubernetes, etc.). El `ENTRYPOINT` usa `PORT` con valor por defecto 8080; alinea esto con `SERVER_PORT` si tu configuración lo espera explícitamente.

### Kubernetes / orquestación (orientación)

- Definir **Deployment** con imagen construida a partir del `Dockerfile`.
- Inyectar configuración sensible mediante **Secrets** (JWT, contraseña DB) y **ConfigMaps** (host DB, nombres de esquema).
- **Probes** HTTP sobre `/swagger` o un endpoint ligero acordado.
- Escalar según CPU/memoria; el stack es reactivo (Netty) pero la base de datos sigue siendo el cuello de botella habitual.

## Seguridad (resumen)

- Rutas públicas: login, registro, revoke y validate (token en cuerpo según contrato).
- Resto de rutas: **Bearer JWT**; los roles en token son `ROLE_ADMIN` / `ROLE_USER` y deben alinearse con `SecurityConfig` (`hasRole("ADMIN")`, etc.).

## Licencia y mantenimiento

Ajusta esta sección según la política de tu organización (licencia, contacto, changelog).
