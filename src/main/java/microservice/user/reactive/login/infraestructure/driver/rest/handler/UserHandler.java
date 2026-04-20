package microservice.user.reactive.login.infraestructure.driver.rest.handler;

import lombok.RequiredArgsConstructor;
import microservice.user.reactive.login.domain.models.UserModel;
import microservice.user.reactive.login.domain.ports.in.IUserPortUseCase;
import microservice.user.reactive.login.infraestructure.driver.rest.dto.req.UserUpdateRequest;
import microservice.user.reactive.login.infraestructure.driver.rest.mapper.UserRestMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class UserHandler {
    private final IUserPortUseCase userUseCase;
    private final UserRestMapper userRestMapper;

    public Mono<ServerResponse> getById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        return userUseCase.getUserById(id)
                .map(userRestMapper::toResponseModel)
                .flatMap(user -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(user));
    }

    public Mono<ServerResponse> getByDni(ServerRequest request) {
        String dni = request.pathVariable("dni");
        return userUseCase.getUserByDni(dni)
                .map(userRestMapper::toResponseModel)
                .flatMap(user -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(user));
    }

    public Mono<ServerResponse> getByName(ServerRequest request) {
        String name = request.queryParam("name").orElse("");
        Flux<UserModel> users = userUseCase.getUsersByName(name)
                .map(userRestMapper::toResponseModel);
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(users, UserModel.class);
    }

    public Mono<ServerResponse> getAll(ServerRequest request) {
        Flux<UserModel> users = userUseCase.getAllUsers()
                .map(userRestMapper::toResponseModel);
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(users, UserModel.class);
    }

    public Mono<ServerResponse> update(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        return request.bodyToMono(UserUpdateRequest.class)
                .map(userRestMapper::toUserModel)
                .flatMap(user -> userUseCase.updateUser(user, id))
                .map(userRestMapper::toResponseModel)
                .flatMap(updated -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(updated));
    }

    public Mono<ServerResponse> delete(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        return userUseCase.deleteUser(id)
                .then(ServerResponse.noContent().build());
    }

}
