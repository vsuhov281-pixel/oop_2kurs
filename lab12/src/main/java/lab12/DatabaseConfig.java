package lab12;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {

    private static final Properties properties =
            new Properties();

    static {
        try (InputStream input = DatabaseConfig.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Файл application.properties не найден");
            }

            properties.load(new InputStreamReader(input, StandardCharsets.UTF_8));

        } catch (IOException e) {
            throw new RuntimeException(
                    "Ошибка загрузки конфигурации", e);
        }

        Path localConfig = Path.of("application-local.properties");
        if (Files.exists(localConfig)) {
            try (Reader reader = Files.newBufferedReader(localConfig, StandardCharsets.UTF_8)) {
                properties.load(reader);
            } catch (IOException e) {
                throw new IllegalStateException("Ошибка чтения локальных настроек PostgreSQL", e);
            }
        }

        if (getPassword() == null || getPassword().isBlank()) {
            throw new IllegalStateException(
                    "Укажите db.password в файле application-local.properties");
        }
    }

    public static String getUrl() {
        return properties.getProperty("db.url");
    }

    public static String getUser() {
        return properties.getProperty("db.user");
    }

    public static String getPassword() {
        return properties.getProperty("db.password");
    }

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                getUrl(),
                getUser(),
                getPassword()
        );
    }
}
