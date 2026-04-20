package microservice.user.reactive.login.infraestructure.driver.rest.mapper;

import microservice.user.reactive.login.domain.models.UserModel;
import microservice.user.reactive.login.infraestructure.driver.rest.dto.req.RegisterRequest;
import microservice.user.reactive.login.infraestructure.driver.rest.dto.req.UserUpdateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = AuthRestMapper.class,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public interface UserRestMapper {

    @Mapping(target = "roles", source = "roles", qualifiedByName = "mapRoles")
    UserModel toUserModel(RegisterRequest request);
    UserModel toUserModel(UserUpdateRequest request);

    @Mapping(target = "password", ignore = true)
    UserModel toResponseModel(UserModel userModel);

    List<UserModel> toResponseModelList(List<UserModel> users);

    void updateModel(UserModel source, @MappingTarget UserModel target);
}
