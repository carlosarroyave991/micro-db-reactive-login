package microservice.user.reactive.login.infraestructure.driver.rest.handler;

import lombok.RequiredArgsConstructor;
import microservice.user.reactive.login.domain.ports.in.IAuthPortUseCase;
import microservice.user.reactive.login.infraestructure.driver.rest.dto.req.LoginRequest;
import microservice.user.reactive.login.infraestructure.driver.rest.dto.req.RegisterRequest;
import microservice.user.reactive.login.infraestructure.driver.rest.dto.req.TokenRequest;
import microservice.user.reactive.login.infraestructure.driver.rest.mapper.AuthRestMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class AuthHandler {

    private final IAuthPortUseCase authUseCase;
    private final AuthRestMapper authRestMapper;

    public Mono<ServerResponse> login(ServerRequest request) {
        return request.bodyToMono(LoginRequest.class)
                .map(authRestMapper::toAuthModel)
                .flatMap(authUseCase::authenticateUser)
                .flatMap(token -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(token));
    }

    public Mono<ServerResponse> register(ServerRequest request) {
        return request.bodyToMono(RegisterRequest.class)
                .map(authRestMapper::toUserModel)
                .flatMap(authUseCase::register)
                .flatMap(user -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(user));
    }

    public Mono<ServerResponse> revoke(ServerRequest request) {
        return request.bodyToMono(TokenRequest.class)
                .map(TokenRequest::getToken) // Extraemos el token directamente
                .flatMap(authUseCase::revokeToken)
                .flatMap(revoked -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(revoked));
    }

    public Mono<ServerResponse> validate(ServerRequest request) {
        return request.bodyToMono(TokenRequest.class)
                .map(TokenRequest::getToken) // Extraemos el token directamente
                .flatMap(authUseCase::validateToken)
                .flatMap(valid -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(valid));
    }
}