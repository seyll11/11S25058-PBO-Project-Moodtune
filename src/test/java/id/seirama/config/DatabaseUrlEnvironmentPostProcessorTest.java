package id.seirama.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DatabaseUrlEnvironmentPostProcessorTest {
    private final DatabaseUrlEnvironmentPostProcessor processor = new DatabaseUrlEnvironmentPostProcessor();

    @Test
    void convertsPostgresConnectionStringFromCloudProvider() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("DATABASE_URL",
                "postgresql://seirama:s%40cret@db.example.com:5432/seirama");

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertEquals("jdbc:postgresql://db.example.com:5432/seirama",
                environment.getProperty("spring.datasource.url"));
        assertEquals("seirama", environment.getProperty("spring.datasource.username"));
        assertEquals("s@cret", environment.getProperty("spring.datasource.password"));
    }

    @Test
    void addsSslModeForManagedRenderHost() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("DATABASE_URL",
                "postgres://user:pass@dpg-example-a.oregon-postgres.render.com/seirama");

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertEquals("jdbc:postgresql://dpg-example-a.oregon-postgres.render.com/seirama?sslmode=require",
                environment.getProperty("spring.datasource.url"));
    }

    @Test
    void leavesPlainJdbcUrlUntouched() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("DATABASE_URL", "jdbc:postgresql://localhost:5432/seirama");

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertNull(environment.getProperty("spring.datasource.url"));
    }
}
