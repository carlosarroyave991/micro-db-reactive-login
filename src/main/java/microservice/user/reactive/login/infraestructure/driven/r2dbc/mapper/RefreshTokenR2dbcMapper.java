package microservice.user.reactive.login.infraestructure.driven.r2dbc.mapper;

import microservice.user.reactive.login.domain.models.RefreshTokenModel;
import microservice.user.reactive.login.infraestructure.driven.r2dbc.entity.RefreshTokenEntity;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
public interface RefreshTokenR2dbcMapper {

    // De Modelo a Entidad (para guardar en DB)
    RefreshTokenEntity toEntity(RefreshTokenModel model);

    // De Entidad a Modelo (para lectura y validación)
    RefreshTokenModel toModel(RefreshTokenEntity entity);
}
