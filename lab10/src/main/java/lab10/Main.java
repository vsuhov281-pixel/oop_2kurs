
package lab10;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final int THREAD_COUNT = 3;
    private static final int TIMEOUT = 25;

    public static void main(String[] args)
            throws IOException, InterruptedException {

        // Генерация CSV-файлов
        List<Path> files = CsvGenerator.generate();

        SequentialLoader sequentialLoader =
                new SequentialLoader();

        ParallelLoader parallelLoader =
                new ParallelLoader(THREAD_COUNT, TIMEOUT);

        // Последовательная загрузка
        System.out.println(
                "\n=== Последовательная загрузка ===");

        long start = System.nanoTime();

        List<Hotel> sequentialHotels =
                sequentialLoader.loadFiles(files);

        double sequentialTime =
                (System.nanoTime() - start) / 1_000_000.0;

        // Параллельная загрузка
        System.out.println(
                "\n=== Параллельная загрузка ===");

        start = System.nanoTime();

        List<Hotel> parallelHotels =
                parallelLoader.loadFiles(files);

        double parallelTime =
                (System.nanoTime() - start) / 1_000_000.0;

        // Фильтрация отелей
        List<Hotel> filteredSequential =
                sequentialHotels.stream()
                        .filter(hotel -> hotel.getRating() > 4.0)
                        .toList();

        List<Hotel> filteredParallel =
                parallelHotels.stream()
                        .filter(hotel -> hotel.getRating() > 4.0)
                        .toList();

        // Вывод результатов
        System.out.println("\n=== Результаты ===");

        System.out.println("\nПоследовательная загрузка:");

        System.out.println("Всего отелей: " +
                sequentialHotels.size());

        System.out.println("Рейтинг > 4.0: " +
                filteredSequential.size());

        System.out.printf("Время: %.2f мс%n",
                sequentialTime);

        System.out.println("\nПараллельная загрузка:");

        System.out.println("Всего отелей: " +
                parallelHotels.size());

        System.out.println("Рейтинг > 4.0: " +
                filteredParallel.size());

        System.out.printf("Время: %.2f мс%n",
                parallelTime);

        // Сравнение производительности
        System.out.println("\n=== Сравнение ===");

        System.out.printf("Ускорение: %.2fx%n",
                sequentialTime / parallelTime);

        System.out.printf("Экономия времени: %.2f мс%n",
                sequentialTime - parallelTime);

        // Проверка совпадения результатов по ID
        boolean sameIds = filteredSequential.stream()
                .map(Hotel::getId)
                .toList()
                .equals(
                        filteredParallel.stream()
                                .map(Hotel::getId)
                                .toList()
                );

        boolean successful =
                sequentialHotels.size() == 40000
                && parallelHotels.size() == 40000
                && filteredSequential.size() == 24000
                && filteredParallel.size() == 24000
                && sameIds;

        System.out.println(
                "Идентификаторы отелей совпадают: " + sameIds);

        System.out.println(
                "Проверка результатов: " +
                (successful ? "УСПЕШНО" : "ОШИБКА"));

        // Вывод первых пяти подходящих отелей
        System.out.println(
                "\n=== Первые 5 подходящих отелей ===");

        filteredParallel.stream()
                .limit(5)
                .forEach(System.out::println);
    }
}
