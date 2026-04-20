package microservice.user.reactive.login.infraestructure.driven.r2dbc.config;

import io.r2dbc.pool.ConnectionPool;
import io.r2dbc.pool.ConnectionPoolConfiguration;
import io.r2dbc.postgresql.PostgresqlConnectionFactoryProvider;
import io.r2dbc.postgresql.client.SSLMode;
import io.r2dbc.spi.ConnectionFactory;
import io.r2dbc.spi.ConnectionFactoryOptions;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.r2dbc.ConnectionFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
@EnableConfigurationProperties(PostgresqlConnectionProperties.class)
public class PostgreSqlConnectionPool {

    public static final int INITIAL_SIZE = 5;
    public static final int MAX_SIZE = 10;
    public static final int MAX_IDLE_TIME = 60;
    public static final int CONNECTION_TIMEOUT = 30;

    @Bean
    public ConnectionPool getConnectionConfig(PostgresqlConnectionProperties properties) {
        ConnectionFactoryOptions.Builder options = ConnectionFactoryOptions.builder()
                .option(ConnectionFactoryOptions.DRIVER, PostgresqlConnectionFactoryProvider.POSTGRESQL_DRIVER)
                .option(ConnectionFactoryOptions.HOST, properties.host())
                .option(ConnectionFactoryOptions.PORT, properties.port())
                .option(ConnectionFactoryOptions.DATABASE, properties.database())
                .option(ConnectionFactoryOptions.USER, properties.username())
                .option(ConnectionFactoryOptions.PASSWORD, properties.password())
                .option(ConnectionFactoryOptions.CONNECT_TIMEOUT, java.time.Duration.ofSeconds(CONNECTION_TIMEOUT))
                .option(PostgresqlConnectionFactoryProvider.SSL_MODE, SSLMode.ALLOW);

        if (StringUtils.hasText(properties.schema())) {
            options.option(PostgresqlConnectionFactoryProvider.SCHEMA, properties.schema());
        }

        // ConnectionFactory "options-capable": necesario para spring.sql.init con R2DBC (schema.sql)
        ConnectionFactory upstream = ConnectionFactoryBuilder.withOptions(options).build();

        ConnectionPoolConfiguration poolConfiguration = ConnectionPoolConfiguration.builder()
                .connectionFactory(upstream)
                .name("api-postgres-connection-pool")
                .initialSize(INITIAL_SIZE)
                .maxSize(MAX_SIZE)
                .maxIdleTime(java.time.Duration.ofMinutes(MAX_IDLE_TIME))
                .maxCreateConnectionTime(java.time.Duration.ofSeconds(CONNECTION_TIMEOUT))
                .validationQuery("SELECT 1")
                .build();

        return new ConnectionPool(poolConfiguration);
    }
}
