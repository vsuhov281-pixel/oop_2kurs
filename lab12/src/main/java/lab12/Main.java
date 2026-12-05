package lab12;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args)
            throws SQLException {

        HotelDao dao = new HotelDaoImpl();
        HotelService service = new HotelService();

        boolean poolStarted = false;

        try {

            try (Connection conn =
                         DataSourceProvider.getConnection()) {

                poolStarted = true;
            }

            DatabaseInitializer.createTables();

            // Создаём отдельные тестовые города
            long krasnodar =
                    DatabaseInitializer.createCity("Краснодар");

            long sochi =
                    DatabaseInitializer.createCity("Сочи");

            long moscow =
                    DatabaseInitializer.createCity("Москва");

            long kazan =
                    DatabaseInitializer.createCity("Казань");

            // 1. Успешный перенос
            System.out.println("\n=== Перенос отелей ===");

            dao.batchInsert(List.of(
                    new Hotel(0, "Grand Hotel",
                            krasnodar, 5, 100, 4.8, "H001"),

                    new Hotel(0, "Premium Hotel",
                            krasnodar, 4, 80, 4.5, "H002"),

                    new Hotel(0, "Sea Hotel",
                            sochi, 5, 120, 4.9, "H003")
            ));

            System.out.println("Краснодар: "
                    + dao.countByCity(krasnodar));

            System.out.println("Сочи: "
                    + dao.countByCity(sochi));

            int transferred =
                    service.transferHotels(krasnodar, sochi);

            System.out.println("Перенесено: " + transferred);

            System.out.println("Краснодар после переноса: "
                    + dao.countByCity(krasnodar));

            System.out.println("Сочи после переноса: "
                    + dao.countByCity(sochi));

            // 2. Проверка отката при конфликте
            System.out.println("\n=== Проверка rollback ===");

            dao.batchInsert(List.of(
                    new Hotel(0, "Hotel Moscow",
                            moscow, 5, 100, 4.8, "H100"),

                    new Hotel(0, "Hotel Moscow 2",
                            moscow, 4, 50, 4.4, "H101"),

                    new Hotel(0, "Hotel Kazan",
                            kazan, 4, 80, 4.5, "H100")
            ));

            try {

                service.transferHotels(moscow, kazan);

                throw new IllegalStateException(
                        "Конфликт не был обнаружен");

            } catch (SQLException e) {

                if (!"23505".equals(e.getSQLState())) {
                    throw e;
                }

                System.out.println(e.getMessage());
            }

            System.out.println("Москва: "
                    + dao.countByCity(moscow));

            System.out.println("Казань: "
                    + dao.countByCity(kazan));

            // 3. Сравнение вставки 6000 записей
            System.out.println("\n=== Сравнение вставки ===");

            long testCity =
                    DatabaseInitializer.createCity("Тестовый город");

            List<Hotel> rowHotels =
                    generateHotels(6000, testCity, "ROW");

            List<Hotel> batchHotels =
                    generateHotels(6000, testCity, "BATCH");

            long start = System.nanoTime();

            int rowCount = dao.insertRowByRow(rowHotels);

            double rowTime =
                    (System.nanoTime() - start) / 1_000_000.0;

            start = System.nanoTime();

            int batchCount = dao.batchInsert(batchHotels);

            double batchTime =
                    (System.nanoTime() - start) / 1_000_000.0;

            System.out.printf(
                    "Построчная: %d записей, %.2f мс%n",
                    rowCount, rowTime);

            System.out.printf(
                    "Пакетная: %d записей, %.2f мс%n",
                    batchCount, batchTime);

            System.out.printf(
                    "Ускорение: %.2fx%n",
                    rowTime / batchTime);

            // 4. Проверка UPSERT
            System.out.println("\n=== UPSERT ===");

            Hotel first = new Hotel(
                    0, "New Hotel", krasnodar,
                    4, 100, 4.2, "UPSERT001");

            dao.saveOrUpdate(first);

            System.out.println("Вставлен: " + first);

            Hotel updated = new Hotel(
                    0, "Updated Hotel", krasnodar,
                    5, 150, 4.9, "UPSERT001");

            dao.saveOrUpdate(updated);

            System.out.println("Обновлён: " + updated);

            System.out.println(
                    "ID совпадают: "
                    + (first.getId() == updated.getId()));

            // 5. Сравнение пула соединений
            System.out.println(
                    "\n=== Сравнение пула: 100 запросов ===");

            service.comparePoolPerformance(100);

            System.out.println("\nЛабораторная выполнена");

        } finally {

            if (poolStarted) {
                DataSourceProvider.close();
            }
        }
    }

    private static List<Hotel> generateHotels(
            int count, long cityId, String prefix) {

        List<Hotel> hotels = new ArrayList<>();

        for (int i = 1; i <= count; i++) {

            hotels.add(new Hotel(
                    0,
                    "Hotel " + i,
                    cityId,
                    i % 5 + 1,
                    20 + i % 200,
                    3.5 + (i % 16) / 10.0,
                    prefix + "-" + i
            ));
        }

        return hotels;
    }
}
