package lab12;

import java.sql.*;
import java.util.List;

public class HotelDaoImpl implements HotelDao {

    private static final String INSERT_SQL = """
            INSERT INTO hotels
            (name, city, stars, rooms_count, rating, hotel_code)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    // Подстановка параметров SQL-запроса
    private void bindHotel(PreparedStatement stmt, Hotel hotel)
            throws SQLException {

        stmt.setString(1, hotel.getName());
        stmt.setLong(2, hotel.getCityId());
        stmt.setInt(3, hotel.getStars());
        stmt.setInt(4, hotel.getRoomsCount());
        stmt.setDouble(5, hotel.getRating());
        stmt.setString(6, hotel.getHotelCode());
    }

    // Построчная вставка
    @Override
    public int insertRowByRow(List<Hotel> hotels)
            throws SQLException {

        int count = 0;

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(INSERT_SQL)) {

            conn.setAutoCommit(true);

            for (Hotel hotel : hotels) {

                bindHotel(stmt, hotel);

                count += stmt.executeUpdate();
            }
        }

        return count;
    }

    // Пакетная вставка
    @Override
    public int batchInsert(List<Hotel> hotels)
            throws SQLException {

        try (Connection conn = DataSourceProvider.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int count = 0;

                try (PreparedStatement stmt =
                             conn.prepareStatement(INSERT_SQL)) {

                    for (Hotel hotel : hotels) {

                        bindHotel(stmt, hotel);

                        stmt.addBatch();
                    }

                    int[] results = stmt.executeBatch();

                    for (int result : results) {

                        if (result == Statement.SUCCESS_NO_INFO) {
                            count++;
                        } else if (result == 1) {
                            count++;
                        } else {
                            throw new SQLException(
                                    "Ошибка пакетной вставки");
                        }
                    }

                    if (count != hotels.size()) {
                        throw new SQLException(
                                "Вставлены не все записи");
                    }
                }

                conn.commit();

                return count;

            } catch (SQLException | RuntimeException e) {

                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    // UPSERT — вставка или обновление
    @Override
    public Hotel saveOrUpdate(Hotel hotel)
            throws SQLException {

        String sql = """
                INSERT INTO hotels
                (name, city, stars, rooms_count, rating, hotel_code)
                VALUES (?, ?, ?, ?, ?, ?)

                ON CONFLICT (city, hotel_code)
                DO UPDATE SET
                    name = EXCLUDED.name,
                    stars = EXCLUDED.stars,
                    rooms_count = EXCLUDED.rooms_count,
                    rating = EXCLUDED.rating

                RETURNING id
                """;

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            bindHotel(stmt, hotel);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    hotel.setId(rs.getLong("id"));

                    return hotel;
                }

                throw new SQLException("UPSERT не выполнен");
            }
        }
    }

    // Подсчёт отелей в городе
    @Override
    public long countByCity(long cityId)
            throws SQLException {

        String sql = """
                SELECT COUNT(*) FROM hotels
                WHERE city = ?
                """;

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setLong(1, cityId);

            try (ResultSet rs = stmt.executeQuery()) {

                rs.next();

                return rs.getLong(1);
            }
        }
    }
}
