
package lab10;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.logging.Logger;

public class ParallelLoader {

    private static final Logger logger =
            Logger.getLogger(ParallelLoader.class.getName());

    private final int threadCount;
    private final int timeout;

    public ParallelLoader(int threadCount, int timeout) {
        this.threadCount = threadCount;
        this.timeout = timeout;
    }

    public List<Hotel> loadFiles(List<Path> files)
            throws InterruptedException {

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        List<Future<List<Hotel>>> futures =
                new ArrayList<>();

        List<Hotel> allHotels = new ArrayList<>();

        try {

            // Отправляем задачи в пул потоков
            for (Path file : files) {

                HotelLoader loader = new HotelLoader(file);

                Future<List<Hotel>> future =
                        executor.submit(loader);

                futures.add(future);
            }

            // Получаем результаты выполнения задач
            for (int i = 0; i < futures.size(); i++) {

                Future<List<Hotel>> future = futures.get(i);

                try {

                    List<Hotel> hotels =
                            future.get(timeout, TimeUnit.SECONDS);

                    allHotels.addAll(hotels);

                } catch (TimeoutException e) {

                    future.cancel(true);

                    logger.warning(
                            "Превышен таймаут: " + files.get(i));

                } catch (ExecutionException e) {

                    logger.severe(
                            "Ошибка загрузки: " + files.get(i) +
                            ": " + e.getCause());
                }
            }

            // Корректное завершение пула потоков
            executor.shutdown();

            if (!executor.awaitTermination(
                    5, TimeUnit.SECONDS)) {

                executor.shutdownNow();
            }

            return allHotels;

        } finally {

            if (!executor.isTerminated()) {
                executor.shutdownNow();
            }
        }
    }
}
