package microservice.user.reactive.login.infraestructure.driven.r2dbc.mapper;

import microservice.user.reactive.login.domain.models.RoleModel;
import microservice.user.reactive.login.domain.models.UserModel;
import microservice.user.reactive.login.domain.models.enums.RoleType;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.entity.RoleEntity;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserR2dbcMapper {

    // 1. De Modelo a Entidad (MapStruct ignora automáticamente la lista de roles
    // porque UserEntity no tiene ese campo).
    UserEntity toEntity(UserModel model);

    // 2. De Entidad a Modelo uniendo la lista de roles.
    // Al recibir dos parámetros, le indicamos explícitamente de dónde sacar los roles.
    @Mapping(target = "roles", source = "roles")
    UserModel toModel(UserEntity entity, List<RoleModel> roles);

    // 3. De Entidad a Modelo para el Rol.
    // MapStruct es lo suficientemente inteligente para usar RoleType.valueOf()
    // automáticamente al ver que el origen es un String y el destino un Enum.
    RoleModel toRoleModel(RoleEntity roleEntity);
}
