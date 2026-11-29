package lab11;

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

    private final String url;
    private final String user;
    private final String password;

    public DatabaseConfig() throws SQLException {
        Properties properties = new Properties();
        Path localConfig = Path.of("application-local.properties");

        try (InputStream input = DatabaseConfig.class.getResourceAsStream("/application.properties")) {
            if (input == null) {
                throw new SQLException("В ресурсах проекта отсутствует файл application.properties");
            }
            properties.load(new InputStreamReader(input, StandardCharsets.UTF_8));
        } catch (IOException | IllegalArgumentException e) {
            throw new SQLException("Не удалось прочитать application.properties", e);
        }

        if (Files.exists(localConfig)) {
            try (Reader reader = Files.newBufferedReader(localConfig, StandardCharsets.UTF_8)) {
                properties.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                throw new SQLException("Не удалось прочитать " + localConfig.toAbsolutePath(), e);
            }
        }

        url = requiredProperty(properties, "db.url");
        user = requiredProperty(properties, "db.user");
        password = properties.getProperty("db.password", "");
        if (password.isBlank() || "CHANGE_ME".equals(password.strip())) {
            throw new SQLException("Укажите db.password в файле " + localConfig.toAbsolutePath());
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static String requiredProperty(Properties properties, String name) throws SQLException {
        String value = properties.getProperty(name);
        if (value == null || value.isBlank()) {
            throw new SQLException("В настройках подключения отсутствует параметр " + name);
        }
        return value.strip();
    }
}
