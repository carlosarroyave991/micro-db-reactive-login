package microservice.user.reactive.login.domain.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Modelo user_role creado para el dominio
 * La idea es que sea inmutable para garantizar consistencia
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserRoleModel {
    private Long id;
    private Long userId;
    private Long roleId;
}
