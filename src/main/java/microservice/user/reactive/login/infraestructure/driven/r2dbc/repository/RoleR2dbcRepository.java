package microservice.user.reactive.login.infraestructure.driven.r2dbc.repository;

import microservice.user.reactive.login.infraestructure.driven.r2dbc.entity.RoleEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface RoleR2dbcRepository extends ReactiveCrudRepository<RoleEntity, Long> {
    Mono<RoleEntity> findByName(String name);
}
