package microservice.user.reactive.login.infraestructure.driven.r2dbc.adapter;

import lombok.RequiredArgsConstructor;
import microservice.user.reactive.login.domain.models.RefreshTokenModel;
import microservice.user.reactive.login.domain.models.RoleModel;
import microservice.user.reactive.login.domain.models.UserModel;
import microservice.user.reactive.login.domain.models.enums.RoleType;
import microservice.user.reactive.login.domain.ports.out.AuthPersistencePort;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.entity.RoleEntity;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.entity.UserEntity;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.mapper.RefreshTokenR2dbcMapper;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.mapper.UserR2dbcMapper;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.repository.RefreshTokenR2dbcRepository;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.repository.RoleR2dbcRepository;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.repository.UserR2dbcRepository;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.repository.UserRoleR2dbcRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthR2dbcAdapter implements AuthPersistencePort {

    private final UserR2dbcRepository userRepository;
    private final RoleR2dbcRepository roleRepository;
    private final UserRoleR2dbcRepository userRoleRepository;
    private final RefreshTokenR2dbcRepository refreshTokenRepository;
    private final UserR2dbcMapper userMapper;
    private final RefreshTokenR2dbcMapper refreshTokenMapper;

    @Override
    public Mono<UserModel> findByEmail(String email) {
        return userRepository.findByEmail(email)
                .flatMap(this::toUserModelWithRoles);
    }

    @Override
    public Mono<UserModel> save(UserModel user) {
        UserEntity toSave = userMapper.toEntity(user);
        return userRepository.save(toSave)
                .flatMap(savedUser -> resolveRoleForRegistration(user)
                        .flatMap(role -> userRoleRepository.insertUserRole(savedUser.getId(), role.getId()))
                        .thenReturn(savedUser))
                .flatMap(this::toUserModelWithRoles);
    }

    @Override
    public Mono<Void> updateLastLogin(Long userId, OffsetDateTime lastLogin) {
        return userRepository.updateLastLogin(userId, lastLogin).then();
    }

    @Override
    public Mono<RefreshTokenModel> saveRefreshToken(RefreshTokenModel refreshToken) {
        return refreshTokenRepository.save(refreshTokenMapper.toEntity(refreshToken))
                .map(refreshTokenMapper::toModel);
    }

    @Override
    public Mono<RefreshTokenModel> findByTokenHash(String tokenHash) {
        return refreshTokenRepository.findByTokenHash(tokenHash)
                .map(refreshTokenMapper::toModel);
    }

    @Override
    public Mono<Boolean> revokeTokenByHash(String tokenHash) {
        return refreshTokenRepository.revokeTokenByHash(tokenHash)
                .map(rows -> rows > 0);
    }

    @Override
    public Mono<Boolean> revokeAllTokensByUserId(Long userId) {
        return refreshTokenRepository.revokeAllTokensByUserId(userId)
                .map(rows -> rows > 0);
    }

    private Mono<UserModel> toUserModelWithRoles(UserEntity userEntity) {
        return userRoleRepository.findRoleIdsByUserId(userEntity.getId())
                .flatMap(roleRepository::findById)
                .map(userMapper::toRoleModel)
                .collectList()
                .map(roles -> userMapper.toModel(userEntity, roles));
    }

    private Mono<RoleEntity> resolveRoleForRegistration(UserModel user) {
        List<RoleModel> requestedRoles = user.getRoles();
        RoleType roleType = (requestedRoles == null || requestedRoles.isEmpty() || requestedRoles.get(0) == null
                || requestedRoles.get(0).getName() == null)
                ? RoleType.user
                : requestedRoles.get(0).getName();
        return roleRepository.findByName(roleType.name());
    }
}
