package lab13.etl.reader;

import lab13.model.Hotel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CsvParserStrategy implements ParserStrategy {

    private static final Logger LOG = LoggerFactory.getLogger(CsvParserStrategy.class);
    private static final List<String> REQUIRED_COLUMNS = List.of(
            "id", "name", "city", "address", "stars", "roomsCount", "rating");

    @Override
    public List<Hotel> parse(String filePath) throws IOException {
        List<Hotel> hotels = new ArrayList<>();
        int errors = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(filePath), StandardCharsets.UTF_8)) {
            Map<String, Integer> columns = readHeader(reader);
            int lineNumber = 1;
            String line;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                try {
                    List<String> values = parseCsvLine(line);
                    if (values.size() != columns.size()) {
                        throw new IllegalArgumentException("Число полей не совпадает с заголовком");
                    }

                    hotels.add(new Hotel(
                            Long.parseLong(getColumnValue(values, columns, "id").strip()),
                            getColumnValue(values, columns, "name"),
                            getColumnValue(values, columns, "city"),
                            getColumnValue(values, columns, "address"),
                            Integer.parseInt(getColumnValue(values, columns, "stars").strip()),
                            Integer.parseInt(getColumnValue(values, columns, "roomsCount").strip()),
                            Double.parseDouble(getColumnValue(values, columns, "rating").strip()),
                            null));
                } catch (IllegalArgumentException e) {
                    errors++;
                    LOG.warn("CSV {}, строка {} пропущена: {}", filePath, lineNumber, e.getMessage());
                }
            }
        }

        LOG.info("CSV {}: прочитано отелей {}, ошибок {}", filePath, hotels.size(), errors);
        return hotels;
    }

    @Override
    public String getFormat() {
        return "CSV";
    }

    private Map<String, Integer> readHeader(BufferedReader reader) throws IOException {
        String header = reader.readLine();
        if (header == null) {
            throw new IOException("CSV-файл пуст");
        }

        List<String> names;
        try {
            names = parseCsvLine(header.replaceFirst("^\uFEFF", ""));
        } catch (IllegalArgumentException e) {
            throw new IOException("Некорректный заголовок CSV", e);
        }

        Map<String, Integer> columns = new HashMap<>();
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i).strip();
            if (columns.putIfAbsent(name, i) != null) {
                throw new IOException("Столбец указан дважды: " + name);
            }
        }

        List<String> missing = REQUIRED_COLUMNS.stream()
                .filter(name -> !columns.containsKey(name))
                .toList();
        if (!missing.isEmpty()) {
            throw new IOException("В заголовке CSV отсутствуют столбцы: " + String.join(", ", missing));
        }
        return columns;
    }

    private String getColumnValue(List<String> values, Map<String, Integer> columns, String name) {
        return values.get(columns.get(name));
    }

    private List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean afterQuote = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (inQuotes) {
                if (current != '"') {
                    field.append(current);
                } else if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    // Две кавычки внутри поля означают одну кавычку в его значении.
                    field.append('"');
                    i++;
                } else {
                    inQuotes = false;
                    afterQuote = true;
                }
            } else if (current == ',') {
                values.add(field.toString());
                field.setLength(0);
                afterQuote = false;
            } else if (afterQuote) {
                throw new IllegalArgumentException("Лишний символ после закрывающей кавычки");
            } else if (current == '"') {
                if (field.length() != 0) {
                    throw new IllegalArgumentException("Кавычка внутри некавыченного поля");
                }
                inQuotes = true;
            } else {
                field.append(current);
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("Не закрыта кавычка");
        }
        values.add(field.toString());
        return values;
    }
}
