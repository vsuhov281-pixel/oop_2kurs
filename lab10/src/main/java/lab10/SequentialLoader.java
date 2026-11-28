
package lab10;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class SequentialLoader {

    private static final Logger logger =
            Logger.getLogger(SequentialLoader.class.getName());

    public List<Hotel> loadFiles(List<Path> files)
            throws InterruptedException {

        List<Hotel> allHotels = new ArrayList<>();

        for (Path file : files) {

            try {

                HotelLoader loader = new HotelLoader(file);

                List<Hotel> hotels = loader.call();

                allHotels.addAll(hotels);

            } catch (IOException e) {

                logger.severe(
                        "Ошибка загрузки " + file +
                        ": " + e.getMessage()
                );
            }
        }

        return allHotels;
    }
}
