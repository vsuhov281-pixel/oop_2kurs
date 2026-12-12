package lab13.etl.transform;

import lab13.model.Hotel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class HotelClassEnricher {

    private static final Logger LOG = LoggerFactory.getLogger(HotelClassEnricher.class);

    private final Map<Integer, String> classMap = new HashMap<>();

    public HotelClassEnricher(String filePath) throws IOException {
        loadClasses(filePath);
    }

    private void loadClasses(String filePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(filePath), StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null || !"stars,className".equals(header.replaceFirst("^\uFEFF", "").strip())) {
                throw new IOException("Ожидался заголовок stars,className в справочнике " + filePath);
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", 2);
                if (fields.length != 2 || fields[1].isBlank()) {
                    throw new IOException("Некорректная запись справочника в строке " + lineNumber);
                }

                try {
                    classMap.put(Integer.parseInt(fields[0].strip()), fields[1].strip());
                } catch (NumberFormatException e) {
                    throw new IOException("Некорректное число звёзд в строке " + lineNumber, e);
                }
            }
        }
        LOG.info("Справочник {}: загружено классов {}", filePath, classMap.size());
    }

    public Hotel enrich(Hotel hotel) {
        hotel.setHotelClass(classMap.getOrDefault(hotel.getStars(), "Не определён"));
        return hotel;
    }
}
