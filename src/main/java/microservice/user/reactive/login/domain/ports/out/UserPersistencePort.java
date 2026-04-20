package microservice.user.reactive.login.domain.ports.out;

import microservice.user.reactive.login.domain.models.UserModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Se encarga de definir las dependencias externas que el nucleo necesita.
 */
public interface UserPersistencePort {
    // Retorna 0 o 1 usuario por ID
    Mono<UserModel> findById(Long id);

    // Retorna 0 o 1 usuario por DNI
    Mono<UserModel> findByDni(String dni);

    // Retorna 0 o más usuarios que coincidan con el nombre
    Flux<UserModel> findByName(String name);

    // Devuelve todos los usuarios
    Flux<UserModel> findAll();

    // actualiza un usuario
    Mono<UserModel> update(UserModel user);

    // Elimina un usuario
    Mono<Void> deleteById(Long id);
}
