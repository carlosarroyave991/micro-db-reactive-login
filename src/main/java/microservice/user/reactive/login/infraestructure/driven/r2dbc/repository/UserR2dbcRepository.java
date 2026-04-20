package microservice.user.reactive.login.infraestructure.driven.r2dbc.repository;

import microservice.user.reactive.login.infraestructure.driven.r2dbc.entity.UserEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;

public interface UserR2dbcRepository extends ReactiveCrudRepository<UserEntity, Long> {
    Mono<UserEntity> findByEmail(String email);

    Mono<UserEntity> findByDni(String dni);

    Flux<UserEntity> findByNameContainingIgnoreCaseOrLastnameContainingIgnoreCase(String name, String lastname);

    @Modifying
    @Query("UPDATE security.users SET last_login = :lastLogin WHERE id = :userId")
    Mono<Integer> updateLastLogin(Long userId, OffsetDateTime lastLogin);
}
