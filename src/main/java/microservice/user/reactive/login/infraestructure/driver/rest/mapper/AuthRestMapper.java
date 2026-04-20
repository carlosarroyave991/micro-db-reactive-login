package microservice.user.reactive.login.infraestructure.driver.rest.mapper;

import microservice.user.reactive.login.domain.models.AuthModel;
import microservice.user.reactive.login.domain.models.RoleModel;
import microservice.user.reactive.login.domain.models.UserModel;
import microservice.user.reactive.login.domain.models.enums.RoleType;
import microservice.user.reactive.login.infraestructure.driver.rest.dto.req.LoginRequest;
import microservice.user.reactive.login.infraestructure.driver.rest.dto.req.RegisterRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AuthRestMapper {

    AuthModel toAuthModel(LoginRequest request);

    // Mapeamos los roles usando un método personalizado (qualifiedByName)
    // MapStruct mapeará los campos que se llamen igual (email, password, name, etc.) automáticamente
    @Mapping(target = "roles", source = "roles", qualifiedByName = "mapRoles")
    UserModel toUserModel(RegisterRequest request);

    // Método personalizado para manejar la lógica de la lista de Strings a RoleModel
    @Named("mapRoles")
    default List<RoleModel> mapRoles(List<String> roles) {
        if (roles == null || roles.isEmpty()) {
            return List.of();
        }
        // RoleType declara admin, user (minúsculas). valueOf exige el nombre exacto del enum.
        return roles.stream()
                .map(role -> role == null ? null : role.trim().toLowerCase())
                .map(RoleType::valueOf)
                .map(roleType -> new RoleModel(null, roleType)) // Asumimos que ID es null
                .toList();
    }
}