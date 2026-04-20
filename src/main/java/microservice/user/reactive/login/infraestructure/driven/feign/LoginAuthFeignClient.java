package microservice.user.reactive.login.infraestructure.driven.feign;

import feign.Headers;
import feign.RequestLine;
import microservice.user.reactive.login.infraestructure.driver.rest.dto.req.TokenRequest;

/**
 * Cliente declarativo OpenFeign (io.github.openfeign) hacia {@code POST /api/auth/validate},
 * equivalente a {@code AuthHandler#validate}.
 * <p>
 * No usa Spring Cloud OpenFeign para no arrastrar autoconfig MVC incompatible con WebFlux-only.
 * Otros microservicios pueden:
 * <ul>
 *   <li>inyectar el bean {@link LoginAuthFeignClient} si dependen de este artefacto y activan {@code login.feign.enabled=true}, o</li>
 *   <li>copiar esta interfaz y crear el proxy con {@code Feign.builder()…} / Spring Cloud en apps MVC.</li>
 * </ul>
 */
public interface LoginAuthFeignClient {

    @RequestLine("POST /api/auth/validate")
    @Headers("Content-Type: application/json")
    Boolean validateToken(TokenRequest body);
}
