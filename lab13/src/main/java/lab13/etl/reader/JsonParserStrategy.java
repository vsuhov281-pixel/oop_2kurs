package lab13.etl.reader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lab13.model.Hotel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class JsonParserStrategy implements ParserStrategy {

    private static final Logger LOG = LoggerFactory.getLogger(JsonParserStrategy.class);

    @Override
    public List<Hotel> parse(String filePath) throws IOException {
        LOG.info("Чтение JSON из {}", filePath);
        Path path = Path.of(filePath);
        if (!Files.isRegularFile(path)) {
            throw new IOException("JSON-файл не найден: " + filePath);
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        try (BufferedReader file = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            file.mark(1);
            if (file.read() != '\uFEFF') {
                file.reset();
            }

            List<Hotel> hotels = mapper.readValue(file, new TypeReference<List<Hotel>>() {});
            if (hotels == null) {
                throw new IOException("Ожидался JSON-массив отелей");
            }

            LOG.info("Чтение JSON завершено: {} записей", hotels.size());
            return hotels;
        } catch (IOException e) {
            throw new IOException("Не удалось прочитать JSON-файл " + filePath, e);
        }
    }

    @Override
    public String getFormat() {
        return "JSON";
    }
}
