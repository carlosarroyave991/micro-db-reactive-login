package microservice.user.reactive.login.application;

import lombok.RequiredArgsConstructor;
import microservice.user.reactive.login.domain.exception.DuplicateResourceException;
import microservice.user.reactive.login.domain.exception.ValidationException;
import microservice.user.reactive.login.domain.models.AuthModel;
import microservice.user.reactive.login.domain.models.RefreshTokenModel;
import microservice.user.reactive.login.domain.models.TokenModel;
import microservice.user.reactive.login.domain.models.UserModel;
import microservice.user.reactive.login.domain.ports.in.IAuthPortUseCase;
import microservice.user.reactive.login.domain.ports.out.AuthPersistencePort;
import microservice.user.reactive.login.domain.service.*;
import microservice.user.reactive.login.infraestructure.driver.rest.config.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

import static microservice.user.reactive.login.domain.exception.error.CommonErrorCode.*;

@Service
@RequiredArgsConstructor
public class AuthUseCaseImpl implements IAuthPortUseCase {
    private final AuthPersistencePort authPersistencePort;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private final EmailValidationService emailValidationService;
    private final PhoneValidationService phoneValidationService;
    private final DniValidationService dniValidationService;
    private final UserTypeValidationService UserTypeValidationService;
    private final PasswordValidationService passwordValidationService;

    @Value("${application.security.jwt.expiration}")
    private Long accessTokenExpirationMs;

    @Value("${application.security.jwt.refresh-token}")
    private Long refreshTokenExpirationMs;

    @Override
    public Mono<TokenModel> authenticateUser(AuthModel authModel) {
        return authPersistencePort.findByEmail(authModel.getEmail())
                .filter(user -> passwordEncoder.matches(authModel.getPassword(), user.getPassword()))
                .flatMap(user -> {
                    String refreshToken = UUID.randomUUID().toString();
                    
                    var authorities = user.getRoles().stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().name().toUpperCase()))
                            .collect(Collectors.toList());

                    User userDetails = new User(user.getEmail(), user.getPassword(), authorities);
                    String accessToken = jwtUtil.generateToken(userDetails, refreshToken);

                    RefreshTokenModel rtModel = new RefreshTokenModel();
                    rtModel.setUserId(user.getId());
                    rtModel.setTokenHash(refreshToken);
                    rtModel.setExpiresAt(OffsetDateTime.now().plus(Duration.ofMillis(refreshTokenExpirationMs)));
                    rtModel.setRevoked(false);
                    rtModel.setCreatedAt(OffsetDateTime.now());

                    return authPersistencePort.saveRefreshToken(rtModel)
                            .then(authPersistencePort.updateLastLogin(user.getId(), OffsetDateTime.now()))
                            .thenReturn(TokenModel.builder()
                                    .accessToken(accessToken)
                                    .refreshToken(refreshToken)
                                    .expiresIn(accessTokenExpirationMs / 1000)
                                    .build());
                })
                .switchIfEmpty(Mono.error(new ValidationException(INVALID_CREDENTIALS)));
    }

    @Override
    public Mono<UserModel> register(UserModel userModel) {
        if (!emailValidationService.isValidEmail(userModel.getEmail()))
            return Mono.error(new ValidationException(INVALID_EMAIL));
        if (!phoneValidationService.isValidPhone(userModel.getPhone()))
            return Mono.error(new ValidationException(INVALID_PHONE));
        if (!dniValidationService.isValidDni(userModel.getDni()))
            return Mono.error(new ValidationException(INVALID_DNI));
        if (!passwordValidationService.isValidPassword(userModel.getPassword()))
            return Mono.error(new ValidationException(INVALID_PASSWORD));
        if  (!UserTypeValidationService.isValidUserType(userModel.getRoles()))
            return Mono.error(new ValidationException(INVALID_USER_TYPE));

        userModel.setPassword(passwordEncoder.encode(userModel.getPassword()));
        userModel.setIsActive(true);
        userModel.setCreatedAt(OffsetDateTime.now());

        return authPersistencePort.findByEmail(userModel.getEmail())
                .flatMap(existing -> Mono.error(new DuplicateResourceException(EMAIL_ALREADY_EXISTS)))
                .switchIfEmpty(Mono.defer(() -> authPersistencePort.save(userModel)))
                .cast(UserModel.class);
    }

    @Override
    public Mono<Boolean> revokeToken(String token) {
        // Si es un JWT, extraemos el sid (session id) para revocarlo en la base de datos
        if (token.contains(".")) {
            try {
                String sessionId = jwtUtil.getSessionIdFromToken(token);
                return authPersistencePort.revokeTokenByHash(sessionId);
            } catch (Exception e) {
                return Mono.just(false);
            }
        }
        // Si es un refresh token directo
        return authPersistencePort.revokeTokenByHash(token);
    }

    @Override
    public Mono<Boolean> validateToken(String token) {
        // 1. Validar firma y expiración del JWT
        if (token.contains(".")) {
            if (!jwtUtil.validateToken(token)) return Mono.just(false);
            
            try {
                String sessionId = jwtUtil.getSessionIdFromToken(token);
                // 2. Validar estado en base de datos (para detectar Logout)
                return authPersistencePort.findByTokenHash(sessionId)
                        .map(t -> !t.getRevoked() && t.getExpiresAt().isAfter(OffsetDateTime.now()))
                        .defaultIfEmpty(false);
            } catch (Exception e) {
                return Mono.just(false);
            }
        }
        
        // Si es un refresh token
        return authPersistencePort.findByTokenHash(token)
                .map(t -> !t.getRevoked() && t.getExpiresAt().isAfter(OffsetDateTime.now()))
                .defaultIfEmpty(false);
    }
}
