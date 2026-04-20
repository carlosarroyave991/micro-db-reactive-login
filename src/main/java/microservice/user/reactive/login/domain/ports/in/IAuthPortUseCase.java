package microservice.user.reactive.login.domain.ports.in;

import microservice.user.reactive.login.domain.models.AuthModel;
import microservice.user.reactive.login.domain.models.TokenModel;
import microservice.user.reactive.login.domain.models.UserModel;
import reactor.core.publisher.Mono;

/**
 * Se definen las operaciones REST que pueden utilizar para interactuar
 * con el nucreo del sistema.
 */
public interface IAuthPortUseCase {
    // Inicia sesión y devuelve el par de tokens (Access/Refresh)
    Mono<TokenModel> authenticateUser(AuthModel authModel);

    // Registra al usuario y devuelve su información de perfil (sin password)
    Mono<UserModel> register(UserModel userModel);

    /**
     * Invalida un token (Logout).
     * @return true si se revocó exitosamente.
     */
    Mono<Boolean> revokeToken(String token);

    /**
     * Verifica firma, expiración y lista negra.
     * @return true si la sesion todavia no a expirado.
     */
    Mono<Boolean> validateToken(String token);
}
