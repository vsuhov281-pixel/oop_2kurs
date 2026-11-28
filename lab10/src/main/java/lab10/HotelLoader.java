
package lab10;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.logging.Logger;

public class HotelLoader implements Callable<List<Hotel>> {

    private static final Logger logger =
            Logger.getLogger(HotelLoader.class.getName());

    private final Path file;

    public HotelLoader(Path file) {
        this.file = file;
    }

    @Override
    public List<Hotel> call()
            throws IOException, InterruptedException {

        long start = System.nanoTime();

        List<Hotel> hotels = new ArrayList<>();

        int errors = 0;

        try (BufferedReader reader =
                     Files.newBufferedReader(file)) {

            String header = reader.readLine();

            if (!"id,name,city,stars,roomsCount,rating"
                    .equals(header)) {

                throw new IOException(
                        "Некорректный заголовок CSV");
            }

            String line;

            while ((line = reader.readLine()) != null) {

                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException(
                            "Загрузка файла прервана");
                }

                try {

                    String[] fields = line.split(",", -1);

                    if (fields.length != 6) {
                        throw new IllegalArgumentException(
                                "Неверное количество полей");
                    }

                    Hotel hotel = new Hotel(
                            Integer.parseInt(fields[0].trim()),
                            fields[1].trim(),
                            fields[2].trim(),
                            Integer.parseInt(fields[3].trim()),
                            Integer.parseInt(fields[4].trim()),
                            Double.parseDouble(fields[5].trim())
                    );

                    hotels.add(hotel);

                } catch (IllegalArgumentException e) {
                    errors++;
                }
            }
        }

        double duration =
                (System.nanoTime() - start) / 1_000_000.0;

        logger.info(String.format(
                "%s | %s | Отелей: %d | Ошибок: %d | %.2f мс",
                Thread.currentThread().getName(),
                file.getFileName(),
                hotels.size(),
                errors,
                duration
        ));

        return hotels;
    }
}
