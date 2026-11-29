package lab11;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HotelDaoImpl implements HotelDao {

    private static final String INSERT_HOTEL = """
            INSERT INTO hotels (name, city, stars, rooms_count, rating, phone)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_HOTELS =
            "SELECT id, name, city, stars, rooms_count, rating, phone FROM hotels";

    private final DatabaseConfig databaseConfig;

    public HotelDaoImpl(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public Hotel save(Hotel hotel) throws SQLException {
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_HOTEL, Statement.RETURN_GENERATED_KEYS)) {
            setInsertParameters(statement, hotel);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("При сохранении ожидалась одна добавленная запись");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("PostgreSQL не вернул идентификатор сохранённого отеля");
                }
                hotel.setId(keys.getInt("id"));
                return hotel;
            }
        }
    }

    @Override
    public Optional<Hotel> findById(int id) throws SQLException {
        String sql = SELECT_HOTELS + " WHERE id = ?";
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToHotel(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Hotel> findAll() throws SQLException {
        String sql = SELECT_HOTELS + " ORDER BY id";
        List<Hotel> hotels = new ArrayList<>();
        try (Connection connection = databaseConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                hotels.add(mapRowToHotel(rs));
            }
        }
        return hotels;
    }

    @Override
    public List<Hotel> findByCity(String city) throws SQLException {
        String sql = SELECT_HOTELS + " WHERE LOWER(city) = LOWER(?) ORDER BY id";
        List<Hotel> hotels = new ArrayList<>();
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, city);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    hotels.add(mapRowToHotel(rs));
                }
            }
        }
        return hotels;
    }

    @Override
    public boolean updateRating(int id, double rating) throws SQLException {
        Hotel.validateRating(rating);
        String sql = "UPDATE hotels SET rating = ? WHERE id = ?";
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDouble(1, rating);
            statement.setInt(2, id);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM hotels WHERE id = ?";
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public int batchInsert(List<Hotel> hotels) throws SQLException {
        if (hotels.isEmpty()) {
            return 0;
        }

        try (Connection connection = databaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int inserted = 0;
                try (PreparedStatement statement = connection.prepareStatement(INSERT_HOTEL)) {
                    for (Hotel hotel : hotels) {
                        setInsertParameters(statement, hotel);
                        statement.addBatch();
                    }

                    int[] counts = statement.executeBatch();
                    if (counts.length != hotels.size()) {
                        throw new SQLException("PostgreSQL вернул неполный результат пакетной вставки");
                    }
                    for (int count : counts) {
                        if (count == Statement.SUCCESS_NO_INFO || count == 1) {
                            // Каждый запрос в пакете добавляет одну строку.
                            inserted++;
                        } else {
                            throw new SQLException("При пакетной вставке не удалось добавить отель");
                        }
                    }
                }
                connection.commit();
                return inserted;
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    private static void setInsertParameters(PreparedStatement statement, Hotel hotel)
            throws SQLException {
        statement.setString(1, hotel.getName());
        statement.setString(2, hotel.getCity());
        statement.setInt(3, hotel.getStars());
        statement.setInt(4, hotel.getRoomsCount());
        statement.setDouble(5, hotel.getRating());
        statement.setString(6, hotel.getPhone());
    }

    private static Hotel mapRowToHotel(ResultSet rs) throws SQLException {
        return new Hotel(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("city"),
                rs.getInt("stars"),
                rs.getInt("rooms_count"),
                rs.getDouble("rating"),
                rs.getString("phone")
        );
    }
}
