package lab11;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    private final DatabaseConfig databaseConfig;

    public DatabaseInitializer(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public void initialize() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS hotels (
                    id SERIAL PRIMARY KEY,
                    name TEXT NOT NULL CHECK (length(btrim(name)) > 0),
                    city TEXT NOT NULL CHECK (length(btrim(city)) > 0),
                    stars INTEGER NOT NULL CHECK (stars BETWEEN 1 AND 5),
                    rooms_count INTEGER NOT NULL CHECK (rooms_count > 0),
                    rating DOUBLE PRECISION NOT NULL CHECK (rating BETWEEN 0 AND 5),
                    phone TEXT NOT NULL CHECK (length(btrim(phone)) > 0)
                )
                """;

        try (Connection connection = databaseConfig.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }
}
