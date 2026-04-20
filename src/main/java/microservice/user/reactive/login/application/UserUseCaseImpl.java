package microservice.user.reactive.login.application;

import lombok.RequiredArgsConstructor;
import microservice.user.reactive.login.domain.exception.ValidationException;
import microservice.user.reactive.login.domain.models.UserModel;
import microservice.user.reactive.login.domain.ports.in.IUserPortUseCase;
import microservice.user.reactive.login.domain.ports.out.UserPersistencePort;
import microservice.user.reactive.login.domain.service.DniValidationService;
import microservice.user.reactive.login.domain.service.EmailValidationService;
import microservice.user.reactive.login.domain.service.PhoneValidationService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static microservice.user.reactive.login.domain.exception.error.CommonErrorCode.*;

/**
 * Implementación de la lógica de negocio para la gestión de usuarios.
 * Sigue los principios de arquitectura limpia y programación reactiva.
 */
@Service
@RequiredArgsConstructor
public class UserUseCaseImpl implements IUserPortUseCase {

    private final UserPersistencePort userPersistencePort;
    private final EmailValidationService emailValidationService;
    private final PhoneValidationService phoneValidationService;
    private final DniValidationService dniValidationService;

    /**
     * Obtiene un usuario específico por su identificador único.
     * @param id Identificador del usuario.
     * @return Mono con el UserModel encontrado o error USER_NOT_FOUND si no existe.
     */
    @Override
    public Mono<UserModel> getUserById(Long id) {
        return userPersistencePort.findById(id)
                .switchIfEmpty(Mono.error(new ValidationException(USER_NOT_FOUND)));
    }

    /**
     * Obtiene un usuario a través de su número de DNI.
     * @param dni Documento Nacional de Identidad.
     * @return Mono con el UserModel o error DNI_NOT_FOUND si no existe.
     */
    @Override
    public Mono<UserModel> getUserByDni(String dni) {
        if (!dniValidationService.isValidDni(dni)) {
            return Mono.error(new ValidationException(INVALID_DNI));
        }
        return userPersistencePort.findByDni(dni)
                .switchIfEmpty(Mono.error(new ValidationException(DNI_NOT_FOUND)));
    }

    /**
     * Busca usuarios cuyo nombre o apellido coincida con el patrón proporcionado.
     * @param name Nombre o parte del nombre a buscar.
     * @return Flux que emite los usuarios encontrados. Si no hay coincidencias, emite error USER_NAME_NOT_FOUND.
     */
    @Override
    public Flux<UserModel> getUsersByName(String name) {
        return userPersistencePort.findByName(name)
                .switchIfEmpty(Flux.error(new ValidationException(USER_NAME_NOT_FOUND)));
    }

    /**
     * Recupera la lista completa de usuarios registrados en el sistema.
     * @return Flux con todos los usuarios. Emite error DB_EMPTY si no hay registros.
     */
    @Override
    public Flux<UserModel> getAllUsers() {
        return userPersistencePort.findAll()
                .switchIfEmpty(Flux.error(new ValidationException(DB_EMPTY)));
    }

    /**
     * Actualiza la información de un usuario existente.
     * Valida la existencia del usuario y la integridad de los nuevos datos (Email, Teléfono).
     * @param user Objeto con los nuevos datos del usuario.
     * @param id Identificador del usuario a actualizar.
     * @return Mono con el UserModel actualizado.
     */
    @Override
    public Mono<UserModel> updateUser(UserModel user, Long id) {
        return userPersistencePort.findById(id)
                .switchIfEmpty(Mono.error(new ValidationException(USER_NOT_FOUND)))
                .flatMap(existingUser -> {
                    // Validaciones de negocio antes de actualizar
                    if (user.getEmail() != null && !emailValidationService.isValidEmail(user.getEmail())) {
                        return Mono.error(new ValidationException(INVALID_EMAIL));
                    }
                    if (user.getPhone() != null && !phoneValidationService.isValidPhone(user.getPhone())) {
                        return Mono.error(new ValidationException(INVALID_PHONE));
                    }

                    // Mapeo de campos permitidos para actualización
                    if (user.getName() != null) existingUser.setName(user.getName());
                    if (user.getLastname() != null) existingUser.setLastname(user.getLastname());
                    if (user.getEmail() != null) existingUser.setEmail(user.getEmail());
                    if (user.getPhone() != null) existingUser.setPhone(user.getPhone());
                    if (user.getDni() != null) existingUser.setDni(user.getDni());
                    if (user.getIsActive() != null) existingUser.setIsActive(user.getIsActive());

                    return userPersistencePort.update(existingUser);
                });
    }

    /**
     * Elimina lógicamente o físicamente un usuario por su ID.
     * @param id Identificador del usuario a eliminar.
     * @return Mono<Void> que indica la finalización de la operación.
     */
    @Override
    public Mono<Void> deleteUser(Long id) {
        return userPersistencePort.findById(id)
                .switchIfEmpty(Mono.error(new ValidationException(USER_NOT_FOUND)))
                .flatMap(user -> userPersistencePort.deleteById(id));
    }
}
