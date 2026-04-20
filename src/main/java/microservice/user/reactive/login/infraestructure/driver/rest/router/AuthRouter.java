package microservice.user.reactive.login.infraestructure.driver.rest.router;

import microservice.user.reactive.login.infraestructure.driver.rest.handler.AuthHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class AuthRouter {

    @Bean
    public RouterFunction<ServerResponse> authRoutes(AuthHandler authHandler) {
        return route(POST("/api/auth/login"), authHandler::login)
                .andRoute(POST("/api/auth/register"), authHandler::register)
                .andRoute(POST("/api/auth/revoke"), authHandler::revoke)
                .andRoute(POST("/api/auth/validate"), authHandler::validate);
    }
}
