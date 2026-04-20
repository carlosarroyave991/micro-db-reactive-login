package microservice.user.reactive.login.infraestructure.driven.r2dbc.adapter;

import lombok.RequiredArgsConstructor;
import microservice.user.reactive.login.domain.models.UserModel;
import microservice.user.reactive.login.domain.ports.out.UserPersistencePort;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.entity.UserEntity;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.mapper.UserR2dbcMapper;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.repository.RoleR2dbcRepository;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.repository.UserR2dbcRepository;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.repository.UserRoleR2dbcRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class UserR2dbcAdapter implements UserPersistencePort {

    private final UserR2dbcRepository userRepository;
    private final UserRoleR2dbcRepository userRoleRepository;
    private final RoleR2dbcRepository roleRepository;
    private final UserR2dbcMapper userMapper;

    @Override
    public Mono<UserModel> findById(Long id) {
        return userRepository.findById(id)
                .flatMap(this::toUserModelWithRoles);
    }

    @Override
    public Mono<UserModel> findByDni(String dni) {
        return userRepository.findByDni(dni)
                .flatMap(this::toUserModelWithRoles);
    }

    @Override
    public Flux<UserModel> findByName(String name) {
        return userRepository.findByNameContainingIgnoreCaseOrLastnameContainingIgnoreCase(name, name)
                .flatMap(this::toUserModelWithRoles);
    }

    @Override
    public Flux<UserModel> findAll() {
        return userRepository.findAll()
                .flatMap(this::toUserModelWithRoles);
    }

    @Override
    public Mono<UserModel> update(UserModel user) {
        return userRepository.save(userMapper.toEntity(user))
                .flatMap(this::toUserModelWithRoles);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return userRepository.deleteById(id);
    }

    private Mono<UserModel> toUserModelWithRoles(UserEntity userEntity) {
        return userRoleRepository.findRoleIdsByUserId(userEntity.getId())
                .flatMap(roleRepository::findById)
                .map(userMapper::toRoleModel)
                .collectList()
                .map(roles -> userMapper.toModel(userEntity, roles));
    }
}
