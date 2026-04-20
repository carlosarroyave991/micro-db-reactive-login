package microservice.user.reactive.login.infraestructure.driver.rest.config.security;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import microservice.user.reactive.login.domain.ports.out.AuthPersistencePort;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;

@AllArgsConstructor
@Component
public class JwtAuthenticationWebFilter implements WebFilter {
    private final JwtUtil jwtUtil;
    private final AuthPersistencePort authPersistencePort;
    private final JwtBlackListService jwtBlackListService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return chain.filter(exchange);
        }

        String token = authHeader.substring(7);
        if (jwtBlackListService.isBlacklisted(token) || !jwtUtil.validateToken(token)) {
            return unauthorized();
        }

        final String sessionId;
        try {
            sessionId = jwtUtil.getSessionIdFromToken(token);
        } catch (Exception e) {
            return unauthorized();
        }

        if (sessionId == null || sessionId.isBlank()) {
            return unauthorized();
        }

        return authPersistencePort.findByTokenHash(sessionId)
                .filter(rt -> !Boolean.TRUE.equals(rt.getRevoked())
                        && rt.getExpiresAt() != null
                        && rt.getExpiresAt().isAfter(OffsetDateTime.now()))
                .switchIfEmpty(unauthorized())
                .flatMap(rt -> {
                    Authentication auth = jwtUtil.getAuthentication(token);
                    return chain.filter(exchange)
                            .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));
                });
    }

    private <T> Mono<T> unauthorized() {
        return Mono.error(new BadCredentialsException("Invalid or revoked token"));
    }
}
