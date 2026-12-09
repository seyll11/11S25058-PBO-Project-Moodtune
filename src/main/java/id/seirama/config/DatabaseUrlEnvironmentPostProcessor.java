package id.seirama.config;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Mengubah URL database gaya cloud menjadi URL JDBC yang dimengerti Spring Boot.
 *
 * <p>Render, Neon, Railway, dan beberapa penyedia lain memberi connection string
 * seperti {@code postgresql://user:password@host:5432/database}. Spring Boot
 * membutuhkan {@code jdbc:postgresql://...}. Kelas ini menjembatani keduanya
 * sehingga cukup menyalin DATABASE_URL dari dashboard penyedia.</p>
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {
    private static final Log LOG = LogFactory.getLog(DatabaseUrlEnvironmentPostProcessor.class);
    private static final String PROPERTY_SOURCE = "seiramaDatabaseUrl";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String raw = firstNonBlank(
                environment.getProperty("DATABASE_URL"),
                environment.getProperty("SPRING_DATASOURCE_URL"));
        if (raw == null) {
            applyDelcomVariables(environment);
            return;
        }

        String value = raw.trim();
        if (value.regionMatches(true, 0, "jdbc:", 0, 5)) {
            // Sudah berupa URL JDBC; biarkan konfigurasi standar yang menanganinya.
            return;
        }

        String driver;
        if (value.regionMatches(true, 0, "postgres://", 0, 11)
                || value.regionMatches(true, 0, "postgresql://", 0, 13)) {
            driver = "postgresql";
        } else if (value.regionMatches(true, 0, "mysql://", 0, 8)) {
            driver = "mysql";
        } else {
            return;
        }

        ParsedDatabaseUrl parsed = parse(value, driver);
        if (parsed == null) {
            return;
        }

        String jdbcUrl = parsed.jdbcUrl();
        boolean managedPostgres = "postgresql".equals(driver) && parsed.host() != null
                && (parsed.host().endsWith(".render.com") || parsed.host().endsWith(".neon.tech"));
        if (managedPostgres && parsed.sslMode() == null) {
            jdbcUrl = appendQuery(jdbcUrl, "sslmode=require");
        }

        Map<String, Object> properties = new HashMap<>();
        properties.put("spring.datasource.url", jdbcUrl);
        if (!hasText(environment.getProperty("DATABASE_USERNAME"))
                && !hasText(environment.getProperty("SPRING_DATASOURCE_USERNAME"))
                && parsed.username() != null) {
            properties.put("spring.datasource.username", parsed.username());
        }
        if (!hasText(environment.getProperty("DATABASE_PASSWORD"))
                && !hasText(environment.getProperty("SPRING_DATASOURCE_PASSWORD"))
                && parsed.password() != null) {
            properties.put("spring.datasource.password", parsed.password());
        }

        environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE, properties));
        LOG.info("DATABASE_URL cloud diubah otomatis menjadi JDBC (" + driver + ").");
    }

    /**
     * Delcom menyediakan DB_CONNECTION, DB_HOST, DB_PORT, DB_DATABASE, DB_USERNAME, DB_PASSWORD
     * (bukan DATABASE_URL). Bila variabel itu ada, susun URL JDBC-nya di sini.
     * Host pgbouncer memakai prepareThreshold=0 agar tidak bentrok dengan prepared statement.
     */
    private void applyDelcomVariables(ConfigurableEnvironment environment) {
        String host = clean(environment.getProperty("DB_HOST"));
        String database = clean(environment.getProperty("DB_DATABASE"));
        if (host == null || database == null) {
            return;
        }
        String connection = clean(environment.getProperty("DB_CONNECTION"));
        boolean mysql = connection != null
                && (connection.equalsIgnoreCase("mysql") || connection.equalsIgnoreCase("mariadb"));
        String port = clean(environment.getProperty("DB_PORT"));
        if (port == null) {
            port = mysql ? "3306" : "5432";
        }

        String url = mysql
                ? "jdbc:mysql://" + host + ":" + port + "/" + database
                    + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
                : "jdbc:postgresql://" + host + ":" + port + "/" + database + "?prepareThreshold=0";

        Map<String, Object> properties = new HashMap<>();
        properties.put("spring.datasource.url", url);
        String username = clean(environment.getProperty("DB_USERNAME"));
        String password = clean(environment.getProperty("DB_PASSWORD"));
        if (username != null) {
            properties.put("spring.datasource.username", username);
        }
        if (password != null) {
            properties.put("spring.datasource.password", password);
        }
        environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE, properties));
        LOG.info("Variabel DB_* (Delcom) dipakai untuk koneksi database " + (mysql ? "MySQL" : "PostgreSQL") + ".");
    }

    /** Buang spasi dan tanda kutip pembungkus (nilai di .env sering berbentuk "nilai"). */
    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String result = value.trim();
        if (isQuoted(result, '"') || isQuoted(result, '\'')) {
            result = result.substring(1, result.length() - 1);
        }
        return result.isBlank() ? null : result;
    }

    private boolean isQuoted(String value, char quote) {
        return value.length() >= 2 && value.charAt(0) == quote && value.charAt(value.length() - 1) == quote;
    }

    @Override
    public int getOrder() {
        // Jalankan setelah ConfigDataEnvironmentPostProcessor membaca application.properties.
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }

    private ParsedDatabaseUrl parse(String raw, String driver) {
        try {
            URI uri = URI.create(raw);
            String host = uri.getHost();
            if (!hasText(host)) {
                LOG.warn("DATABASE_URL tidak memiliki host yang valid; konfigurasi database standar dipakai.");
                return null;
            }

            String database = uri.getPath() == null ? "" : uri.getPath().replaceFirst("^/", "");
            StringBuilder jdbc = new StringBuilder("jdbc:").append(driver).append("://").append(host);
            if (uri.getPort() > 0) {
                jdbc.append(':').append(uri.getPort());
            }
            if (!database.isBlank()) {
                jdbc.append('/').append(database);
            }
            String query = uri.getRawQuery();
            if (hasText(query)) {
                jdbc.append('?').append(query);
            }

            String username = null;
            String password = null;
            String userInfo = uri.getRawUserInfo();
            if (hasText(userInfo)) {
                int separator = userInfo.indexOf(':');
                username = decode(separator >= 0 ? userInfo.substring(0, separator) : userInfo);
                password = separator >= 0 ? decode(userInfo.substring(separator + 1)) : null;
            }

            return new ParsedDatabaseUrl(jdbc.toString(), host.toLowerCase(Locale.ROOT),
                    username, password, sslMode(query));
        } catch (IllegalArgumentException exception) {
            LOG.warn("DATABASE_URL tidak dapat dibaca (" + exception.getMessage()
                    + "); konfigurasi database standar dipakai.");
            return null;
        }
    }

    private String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException exception) {
            return value;
        }
    }

    private String sslMode(String query) {
        if (query == null) {
            return null;
        }
        for (String part : query.split("&")) {
            if (part.regionMatches(true, 0, "sslmode=", 0, 8)) {
                return part.substring(8);
            }
        }
        return null;
    }

    private String appendQuery(String url, String query) {
        return url + (url.contains("?") ? '&' : '?') + query;
    }

    private String firstNonBlank(String first, String second) {
        if (hasText(first)) {
            return first;
        }
        return hasText(second) ? second : null;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private record ParsedDatabaseUrl(String jdbcUrl, String host, String username,
                                     String password, String sslMode) {
    }
}
