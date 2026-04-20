package microservice.user.reactive.login.domain.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Modelo token creado para el dominio.
 * Contiene el conjunto completo de tokens para autenticación y renovación (OAuth2 style).
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TokenModel {
    private String accessToken;
    private String refreshToken;
    private Long expiresIn; // Tiempo de expiración en segundos o milisegundos
}
