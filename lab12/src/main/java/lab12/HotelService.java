package lab12;

import java.sql.*;

public class HotelService {

    // Перенос всех отелей из одного города в другой
    public int transferHotels(long fromCityId, long toCityId)
            throws SQLException {

        if (fromCityId == toCityId) {
            throw new IllegalArgumentException(
                    "Города должны быть разными");
        }

        String checkSql = """
                SELECT h1.hotel_code
                FROM hotels h1
                JOIN hotels h2
                    ON h1.hotel_code = h2.hotel_code
                WHERE h1.city = ?
                  AND h2.city = ?
                """;

        String updateSql = """
                UPDATE hotels
                SET city = ?
                WHERE city = ?
                """;

        try (Connection conn = DataSourceProvider.getConnection()) {

            conn.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            conn.setAutoCommit(false);

            try {

                // Защита от конкурентного изменения таблицы
                try (Statement stmt = conn.createStatement()) {

                    stmt.execute("""
                            LOCK TABLE hotels
                            IN SHARE ROW EXCLUSIVE MODE
                            """);
                }

                // Проверяем конфликты кодов
                try (PreparedStatement stmt =
                             conn.prepareStatement(checkSql)) {

                    stmt.setLong(1, fromCityId);
                    stmt.setLong(2, toCityId);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (rs.next()) {

                            throw new SQLException(
                                    "Конфликт кода отеля: "
                                    + rs.getString("hotel_code"),
                                    "23505"
                            );
                        }
                    }
                }

                // Переносим отели
                int transferred;

                try (PreparedStatement stmt =
                             conn.prepareStatement(updateSql)) {

                    stmt.setLong(1, toCityId);
                    stmt.setLong(2, fromCityId);

                    transferred = stmt.executeUpdate();
                }

                conn.commit();

                return transferred;

            } catch (SQLException | RuntimeException e) {

                try {
                    conn.rollback();
                    System.out.println("Транзакция отменена");
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    // Сравнение соединений с пулом и без пула
    public void comparePoolPerformance(int queryCount)
            throws SQLException {

        long start = System.nanoTime();

        // Без пула
        for (int i = 0; i < queryCount; i++) {

            try (Connection conn =
                         DatabaseConfig.getConnection();
                 PreparedStatement stmt =
                         conn.prepareStatement("SELECT 1");
                 ResultSet rs = stmt.executeQuery()) {

                rs.next();
            }
        }

        double noPoolTime =
                (System.nanoTime() - start) / 1_000_000.0;

        // С пулом
        start = System.nanoTime();

        for (int i = 0; i < queryCount; i++) {

            try (Connection conn =
                         DataSourceProvider.getConnection();
                 PreparedStatement stmt =
                         conn.prepareStatement("SELECT 1");
                 ResultSet rs = stmt.executeQuery()) {

                rs.next();
            }
        }

        double poolTime =
                (System.nanoTime() - start) / 1_000_000.0;

        System.out.printf(
                "Без пула: %.2f мс%n", noPoolTime);

        System.out.printf(
                "С пулом: %.2f мс%n", poolTime);

        System.out.printf(
                "Ускорение: %.2fx%n",
                noPoolTime / poolTime);
    }
}
