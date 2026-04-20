package microservice.user.reactive.login.domain.ports.out;

import microservice.user.reactive.login.domain.models.RefreshTokenModel;
import microservice.user.reactive.login.domain.models.UserModel;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;

/**
 * Se encarga de definir las dependencias externas que el nucleo necesita para la persistencia de autenticación.
 */
public interface AuthPersistencePort {
    
    // Retorna un usuario por Email (incluyendo sus roles)
    Mono<UserModel> findByEmail(String email);
    
    // Guarda un usuario y sus relaciones de roles
    Mono<UserModel> save(UserModel user);

    // Actualiza la última fecha de conexión de un usuario
    Mono<Void> updateLastLogin(Long userId, OffsetDateTime lastLogin);

    // --- Operaciones de Refresh Token ---

    // Guarda un nuevo refresh token en la base de datos
    Mono<RefreshTokenModel> saveRefreshToken(RefreshTokenModel refreshToken);

    // Busca un refresh token por su hash para validarlo
    Mono<RefreshTokenModel> findByTokenHash(String tokenHash);

    // Invalida un token específico (Logout / Revocación)
    Mono<Boolean> revokeTokenByHash(String tokenHash);

    // Invalida todos los tokens de un usuario (Logout Global)
    Mono<Boolean> revokeAllTokensByUserId(Long userId);
}
