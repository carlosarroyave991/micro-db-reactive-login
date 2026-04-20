package microservice.user.reactive.login.infraestructure.driven.r2dbc.repository;

import microservice.user.reactive.login.infraestructure.driven.r2dbc.entity.RefreshTokenEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface RefreshTokenR2dbcRepository extends ReactiveCrudRepository<RefreshTokenEntity, Long> {
    Mono<RefreshTokenEntity> findByTokenHash(String tokenHash);

    @Modifying
    @Query("UPDATE security.refresh_token SET revoked = true WHERE token_hash = :tokenHash")
    Mono<Integer> revokeTokenByHash(String tokenHash);

    @Modifying
    @Query("UPDATE security.refresh_token SET revoked = true WHERE user_id = :userId AND revoked = false")
    Mono<Integer> revokeAllTokensByUserId(Long userId);
}
