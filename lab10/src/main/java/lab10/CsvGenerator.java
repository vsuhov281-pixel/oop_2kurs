
package lab10;

import java.io.BufferedWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvGenerator {

    private static final int FILE_COUNT = 5;
    private static final int HOTELS_PER_FILE = 8000;

    public static List<Path> generate() throws IOException {

        Path directory = findProjectDirectory()
                .resolve("src/main/resources/hotels");

        Files.createDirectories(directory);

        List<Path> files = new ArrayList<>();

        double[] ratings = {3.5, 4.0, 4.2, 4.5, 5.0};

        String[] cities = {
                "Krasnodar",
                "Moscow",
                "Sochi",
                "Kazan",
                "Saint Petersburg"
        };

        for (int f = 1; f <= FILE_COUNT; f++) {

            Path file = directory.resolve(
                    "hotels" + f + ".csv");

            files.add(file);

            if (Files.exists(file)) {
                continue;
            }

            try (BufferedWriter writer =
                         Files.newBufferedWriter(file)) {

                writer.write(
                        "id,name,city,stars,roomsCount,rating");

                writer.newLine();

                for (int i = 0; i < HOTELS_PER_FILE; i++) {

                    int id = (f - 1) * HOTELS_PER_FILE + i + 1;

                    String name = "Hotel " + id;
                    String city = cities[f - 1];
                    int stars = i % 5 + 1;
                    int roomsCount = 20 + i % 181;
                    double rating = ratings[i % ratings.length];

                    writer.write(
                            id + "," +
                            name + "," +
                            city + "," +
                            stars + "," +
                            roomsCount + "," +
                            rating
                    );

                    writer.newLine();
                }
            }

            System.out.println("Создан файл: " + file);
        }

        return files;
    }

    private static Path findProjectDirectory() throws IOException {
        Path classLocation;
        try {
            classLocation = Path.of(CsvGenerator.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
        } catch (URISyntaxException e) {
            throw new IOException("Не удалось определить расположение классов lab10", e);
        }

        for (Path directory = classLocation; directory != null;
             directory = directory.getParent()) {
            if (Files.isRegularFile(directory.resolve("pom.xml"))
                    && Files.isRegularFile(directory.resolve(
                            "src/main/java/lab10/CsvGenerator.java"))) {
                return directory;
            }
        }
        throw new IOException("Каталог проекта lab10 не найден: " + classLocation);
    }
}
