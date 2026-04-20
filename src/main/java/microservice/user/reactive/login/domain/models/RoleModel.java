package microservice.user.reactive.login.domain.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import microservice.user.reactive.login.domain.models.enums.RoleType;

/**
 * Modelo role creado para el dominio
 * La idea es que sea inmutable para garantizar consistencia
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class RoleModel {
    private Long id;
    private RoleType name;
}
