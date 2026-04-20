package microservice.user.reactive.login.infraestructure.driven.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

/**
 * Entidad user creado para el mapeo con la base de datos
 * La idea es que sea inmutable para garantizar consistencia
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "users", schema = "security")
public class UserEntity {
    @Id
    private Long id;
    private String email;
    private String password;
    private String name;
    private String lastname;
    private String phone;
    private String dni;

    @Column("is_active")
    private Boolean isActive;

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("last_login")
    private OffsetDateTime lastLogin;
}
