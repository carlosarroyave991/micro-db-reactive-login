package microservice.user.reactive.login.infraestructure.driver.rest.router;

import microservice.user.reactive.login.infraestructure.driver.rest.handler.UserHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.PUT;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class UserRouter {

    @Bean
    public RouterFunction<ServerResponse> userRoutes(UserHandler userHandler) {
        return route(GET("/api/users"), userHandler::getAll)
                .andRoute(GET("/api/users/id/{id}"), userHandler::getById)
                .andRoute(GET("/api/users/dni/{dni}"), userHandler::getByDni)
                .andRoute(GET("/api/users/search"), userHandler::getByName)
                .andRoute(PUT("/api/users/{id}"), userHandler::update)
                .andRoute(DELETE("/api/users/{id}"), userHandler::delete);
    }
}
