package microservice.user.reactive.login.domain.ports.in;

import microservice.user.reactive.login.domain.models.UserModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Se definen las operaciones REST que pueden utilizar para interactuar
 * con el nucreo del sistema.
 */
public interface IUserPortUseCase {
    // Retorna 0 o 1 usuario
    Mono<UserModel> getUserById(Long id);

    // Retorna 0 o 1 usuario
    Mono<UserModel> getUserByDni(String dni);

    // Retorna 0 o más usuarios que coincidan con el nombre
    Flux<UserModel> getUsersByName(String name);

    // Devuelve todos los usuarios como un flujo reactivo
    Flux<UserModel> getAllUsers();

    // Actualiza un usuario y retorna el usuario actualizado
    Mono<UserModel> updateUser(UserModel user, Long id);

    // Elimina un usuario y retorna una señal de completado
    Mono<Void> deleteUser(Long id);
}
