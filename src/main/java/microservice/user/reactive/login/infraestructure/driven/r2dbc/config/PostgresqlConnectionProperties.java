package microservice.user.reactive.login.infraestructure.driven.r2dbc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades bajo {@code adapters.r2dbc.*} (ver {@code application.properties}).
 */
@ConfigurationProperties(prefix = "adapters.r2dbc")
public record PostgresqlConnectionProperties(
        String host,
        Integer port,
        String database,
        String schema,
        String username,
        String password
) {
}
