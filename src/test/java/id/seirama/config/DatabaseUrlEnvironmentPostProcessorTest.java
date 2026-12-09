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

    // ---- Variabel DB_* dari Delcom ----

    @Test
    void buildsPostgresUrlFromDelcomVariablesAndStripsQuotes() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("DB_CONNECTION", "pgsql");
        environment.setProperty("DB_HOST", "delcom-deployment-pgbouncer");
        environment.setProperty("DB_PORT", "6432");
        environment.setProperty("DB_DATABASE", "db_abc");
        environment.setProperty("DB_USERNAME", "u_abc");
        environment.setProperty("DB_PASSWORD", "\"p@ss\"");

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertEquals("jdbc:postgresql://delcom-deployment-pgbouncer:6432/db_abc?prepareThreshold=0",
                environment.getProperty("spring.datasource.url"));
        assertEquals("u_abc", environment.getProperty("spring.datasource.username"));
        assertEquals("p@ss", environment.getProperty("spring.datasource.password"));
    }

    @Test
    void usesDefaultPostgresPortAndSingleQuotedValues() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("DB_HOST", "localhost");
        environment.setProperty("DB_DATABASE", "seirama");
        environment.setProperty("DB_USERNAME", "'user'");

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertEquals("jdbc:postgresql://localhost:5432/seirama?prepareThreshold=0",
                environment.getProperty("spring.datasource.url"));
        assertEquals("user", environment.getProperty("spring.datasource.username"));
        assertNull(environment.getProperty("spring.datasource.password"));
    }

    @Test
    void buildsMysqlUrlFromDelcomVariables() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("DB_CONNECTION", "mysql");
        environment.setProperty("DB_HOST", "db.local");
        environment.setProperty("DB_DATABASE", "seirama");

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertEquals("jdbc:mysql://db.local:3306/seirama"
                        + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                environment.getProperty("spring.datasource.url"));
    }

    @Test
    void ignoresDelcomVariablesWhenHostOrDatabaseMissingOrBlank() {
        MockEnvironment onlyHost = new MockEnvironment();
        onlyHost.setProperty("DB_HOST", "localhost");
        processor.postProcessEnvironment(onlyHost, new SpringApplication());
        assertNull(onlyHost.getProperty("spring.datasource.url"));

        MockEnvironment blank = new MockEnvironment();
        blank.setProperty("DB_HOST", "   ");
        blank.setProperty("DB_DATABASE", "seirama");
        processor.postProcessEnvironment(blank, new SpringApplication());
        assertNull(blank.getProperty("spring.datasource.url"));

        MockEnvironment empty = new MockEnvironment();
        processor.postProcessEnvironment(empty, new SpringApplication());
        assertNull(empty.getProperty("spring.datasource.url"));
    }

    @Test
    void databaseUrlTakesPrecedenceOverDelcomVariables() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("DATABASE_URL", "postgresql://u:p@host.example.com:5432/app");
        environment.setProperty("DB_HOST", "other");
        environment.setProperty("DB_DATABASE", "other");

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertEquals("jdbc:postgresql://host.example.com:5432/app",
                environment.getProperty("spring.datasource.url"));
    }
}
