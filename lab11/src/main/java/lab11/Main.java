package lab11;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final int BATCH_SIZE = 1000;

    public static void main(String[] args) {
        try {
            DatabaseConfig config = new DatabaseConfig();
            new DatabaseInitializer(config).initialize();
            System.out.println("Подключение к PostgreSQL установлено, таблица hotels готова.");
            demonstrateDao(new HotelDaoImpl(config));
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка работы с PostgreSQL: " + e.getMessage(), e);
        }
    }

    private static void demonstrateDao(HotelDao dao) throws SQLException {
        List<Hotel> hotels = createSampleHotels();
        for (Hotel hotel : hotels) {
            dao.save(hotel);
            System.out.printf("Сохранён отель «%s», присвоен идентификатор %d%n",
                    hotel.getName(), hotel.getId());
        }

        int searchId = hotels.get(0).getId();
        Hotel found = dao.findById(searchId)
                .orElseThrow(() -> new SQLException("Сохранённый отель не найден: " + searchId));
        System.out.println("Поиск по идентификатору: " + found);

        List<Hotel> cityHotels = dao.findByCity("москва");
        System.out.printf("По запросу «москва» найдено отелей: %d%n", cityHotels.size());
        cityHotels.stream().limit(3).forEach(System.out::println);

        int updateId = hotels.get(1).getId();
        if (!dao.updateRating(updateId, 4.9)) {
            throw new SQLException("Не удалось обновить рейтинг отеля " + updateId);
        }
        Hotel updated = dao.findById(updateId)
                .orElseThrow(() -> new SQLException("Обновлённый отель не найден: " + updateId));
        System.out.printf("Новый рейтинг отеля «%s»: %.1f%n",
                updated.getName(), updated.getRating());

        int deleteId = hotels.get(hotels.size() - 1).getId();
        if (!dao.deleteById(deleteId) || dao.findById(deleteId).isPresent()) {
            throw new SQLException("Не удалось подтвердить удаление отеля " + deleteId);
        }
        System.out.printf("Отель %d удалён, повторный поиск ничего не нашёл.%n", deleteId);

        System.out.printf("Записей перед пакетной вставкой: %d%n", dao.findAll().size());

        List<Hotel> batch = createBatchHotels();
        long start = System.nanoTime();
        int inserted = dao.batchInsert(batch);
        double elapsedMillis = (System.nanoTime() - start) / 1_000_000.0;
        List<Hotel> allHotels = dao.findAll();

        System.out.printf("Пакетом вставлено отелей: %d за %.2f мс%n", inserted, elapsedMillis);
        System.out.printf("Итоговое количество записей: %d%n", allHotels.size());
        System.out.println("Примеры последних записей:");
        int fromIndex = Math.max(0, allHotels.size() - 3);
        allHotels.subList(fromIndex, allHotels.size()).forEach(System.out::println);
    }

    private static List<Hotel> createSampleHotels() {
        return List.of(
                new Hotel(0, "Арбат", "Москва", 4, 120, 4.6, "+7 900 100-00-01"),
                new Hotel(0, "Кремлёвский", "Москва", 5, 180, 4.7, "+7 900 100-00-02"),
                new Hotel(0, "Московский дворик", "Москва", 3, 45, 4.1, "+7 900 100-00-03"),
                new Hotel(0, "Нева", "Санкт-Петербург", 4, 90, 4.4, "+7 900 100-00-04"),
                new Hotel(0, "Белые ночи", "Санкт-Петербург", 5, 150, 4.8, "+7 900 100-00-05"),
                new Hotel(0, "Волга", "Казань", 3, 65, 4.0, "+7 900 100-00-06"),
                new Hotel(0, "Казанский кремль", "Казань", 4, 105, 4.5, "+7 900 100-00-07"),
                new Hotel(0, "Ривьера", "Сочи", 5, 200, 4.9, "+7 900 100-00-08"),
                new Hotel(0, "Морской бриз", "Сочи", 3, 70, 4.2, "+7 900 100-00-09"),
                new Hotel(0, "Южный", "Краснодар", 2, 35, 3.8, "+7 900 100-00-10")
        );
    }

    private static List<Hotel> createBatchHotels() {
        List<String> cities = List.of("Москва", "Санкт-Петербург", "Казань", "Сочи", "Краснодар");
        List<Hotel> hotels = new ArrayList<>(BATCH_SIZE);

        for (int i = 0; i < BATCH_SIZE; i++) {
            String name = "Демонстрационный отель " + (i + 1);
            String city = cities.get(i % cities.size());
            int stars = 1 + i % 5;
            int roomsCount = 20 + i % 181;
            double rating = 3.0 + (i % 21) / 10.0;
            String phone = String.format("+7 901 000-%02d-%02d", i / 100, i % 100);
            hotels.add(new Hotel(0, name, city, stars, roomsCount, rating, phone));
        }
        return hotels;
    }
}
