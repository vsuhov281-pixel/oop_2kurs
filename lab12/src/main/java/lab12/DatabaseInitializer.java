package lab12;

import java.sql.*;

public class DatabaseInitializer {

    public static void createTables() throws SQLException {

        String citiesSql = """
                CREATE TABLE IF NOT EXISTS cities (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(150) NOT NULL
                )
                """;

        String hotelsSql = """
                CREATE TABLE IF NOT EXISTS hotels (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    city BIGINT NOT NULL REFERENCES cities(id),
                    stars INTEGER NOT NULL
                        CHECK (stars BETWEEN 1 AND 5),
                    rooms_count INTEGER NOT NULL
                        CHECK (rooms_count > 0),
                    rating DOUBLE PRECISION NOT NULL
                        CHECK (rating BETWEEN 0 AND 5),
                    hotel_code VARCHAR(100) NOT NULL,
                    UNIQUE (city, hotel_code)
                )
                """;

        try (Connection conn = DataSourceProvider.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(citiesSql);
            stmt.execute(hotelsSql);
        }

        System.out.println("Таблицы созданы");
    }

    public static long createCity(String name)
            throws SQLException {

        String sql = """
                INSERT INTO cities (name)
                VALUES (?)
                RETURNING id
                """;

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getLong("id");
                }

                throw new SQLException("Город не создан");
            }
        }
    }
}
