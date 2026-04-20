package microservice.user.reactive.login.infraestructure.driven.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Entidad user_role creado para el mapeo con la base de datos
 * La idea es que sea inmutable para garantizar consistencia
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "user_role", schema = "security")
public class UserRoleEntity {
    @Column("user_id")
    private Long userId;

    @Column("role_id")
    private Long roleId;
}
