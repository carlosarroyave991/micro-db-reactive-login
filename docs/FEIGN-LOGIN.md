# Cliente Feign hacia `POST /api/auth/validate`

Código en el paquete `microservice.user.reactive.login.infraestructure.driven.feign`.

## Por qué no es Spring Cloud OpenFeign en este proyecto

Este microservicio es **solo WebFlux**. `spring-cloud-starter-openfeign` activa autoconfiguración **MVC** (`LifecycleMvcEndpointAutoConfiguration`) y **rompe el arranque**. Por eso se usa **OpenFeign core** (`io.github.openfeign:feign-core` + `feign-jackson`), que es el mismo estilo declarativo sin Spring Cloud.

## Contrato HTTP

- **Método / ruta:** `POST {baseUrl}/api/auth/validate`
- **Cuerpo:** `{"token":"<access JWT o refresh opaco>"}`
- **Respuesta:** JSON booleano `true` o `false`
- **Seguridad:** ruta pública en `SecurityConfig` (no hace falta `Authorization` para llamar a validate).

## En este repositorio

| Propiedad | Descripción |
|-----------|-------------|
| `login.feign.base-url` | URL base del login (ej. `http://login-svc:8080`). En local: `http://127.0.0.1:${SERVER_PORT:8080}`. |
| `login.feign.enabled` | `true` crea el bean `LoginAuthFeignClient`. `false` no crea el proxy (útil en tests u otro micro que solo copia el contrato). |

Inyección:

```java
private final LoginAuthFeignClient loginAuthFeignClient;

boolean ok = loginAuthFeignClient.validateToken(new TokenRequest(jwt));
```

## En otro microservicio (Spring MVC + Spring Cloud OpenFeign)

Añade `spring-cloud-starter-openfeign` y define (puedes copiar la firma desde `LoginAuthFeignClient`):

```java
@FeignClient(name = "login-service", url = "${login.feign.base-url}")
public interface LoginAuthFeignClient {

    @PostMapping(value = "/api/auth/validate", consumes = MediaType.APPLICATION_JSON_VALUE)
    Boolean validateToken(@RequestBody TokenRequest body);
}
```

Configura `login.feign.base-url` al balanceador o al host del micro login. Reutiliza el DTO `TokenRequest` (mismo paquete o copia los campos).

## WebFlux en el consumidor

OpenFeign es **bloqueante**. Desde código reactivo, encapsula la llamada, por ejemplo:

`Mono.fromCallable(() -> client.validateToken(req)).subscribeOn(Schedulers.boundedElastic())`

o usa `WebClient` con el mismo contrato si prefieres stack 100 % reactivo.
