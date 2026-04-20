package microservice.user.reactive.login.infraestructure.driven.r2dbc.repository;

import microservice.user.reactive.login.infraestructure.driven.r2dbc.entity.UserRoleEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserRoleR2dbcRepository extends Repository<UserRoleEntity, Long> {
    @Query("SELECT role_id FROM security.user_role WHERE user_id = :userId")
    Flux<Long> findRoleIdsByUserId(Long userId);

    @Modifying
    @Query("INSERT INTO security.user_role(user_id, role_id) VALUES (:userId, :roleId)")
    Mono<Integer> insertUserRole(Long userId, Long roleId);
}
