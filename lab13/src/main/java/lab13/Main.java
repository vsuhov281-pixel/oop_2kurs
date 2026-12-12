package lab13;

import lab13.etl.pipeline.EtlPipeline;
import lab13.etl.pipeline.EtlResult;
import lab13.etl.reader.CsvParserStrategy;
import lab13.etl.reader.DataSourceReader;
import lab13.etl.reader.JsonParserStrategy;
import lab13.etl.transform.AddressNormalizer;
import lab13.etl.transform.HotelClassEnricher;
import lab13.etl.transform.HotelFilter;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        try {
            DataSourceReader reader = new DataSourceReader(new CsvParserStrategy());
            AddressNormalizer normalizer = new AddressNormalizer();
            HotelFilter filter = new HotelFilter();
            HotelClassEnricher enricher = new HotelClassEnricher(
                    "src/main/resources/hotel_classes.csv");

            EtlPipeline pipeline = new EtlPipeline(reader, normalizer, filter, enricher);

            EtlResult csvResult = pipeline.run(
                    "src/main/resources/hotels.csv", new CsvParserStrategy());
            printResult("CSV", csvResult);

            EtlResult jsonResult = pipeline.run(
                    "src/main/resources/hotels.json", new JsonParserStrategy());
            printResult("JSON", jsonResult);
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка чтения данных: " + e.getMessage(), e);
        }
    }

    private static void printResult(String format, EtlResult result) {
        System.out.println("\n=== Результат " + format + " ===");
        System.out.println(result);
        System.out.println("Первые обработанные отели:");
        result.getHotels().stream().limit(3).forEach(System.out::println);
    }
}
