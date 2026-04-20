package microservice.user.reactive.login.infraestructure.driven.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

/**
 * Entidad refresh_token creado para el mapeo con la base de datos
 * La idea es que sea inmutable para garantizar consistencia
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "refresh_token", schema = "security")
public class RefreshTokenEntity {
    @Id
    private Long id;

    @Column("user_id")
    private Long userId;

    @Column("token_hash")
    private String tokenHash;

    @Column("expires_at")
    private OffsetDateTime expiresAt;

    private Boolean revoked;

    @Column("created_at")
    private OffsetDateTime createdAt;
}
