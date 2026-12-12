package lab13.etl.pipeline;

import lab13.etl.reader.DataSourceReader;
import lab13.etl.reader.ParserStrategy;
import lab13.etl.transform.AddressNormalizer;
import lab13.etl.transform.HotelClassEnricher;
import lab13.etl.transform.HotelFilter;
import lab13.model.Hotel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class EtlPipeline {

    private static final Logger LOG = LoggerFactory.getLogger(EtlPipeline.class);

    private final DataSourceReader reader;
    private final AddressNormalizer normalizer;
    private final HotelFilter filter;
    private final HotelClassEnricher enricher;

    public EtlPipeline(DataSourceReader reader, AddressNormalizer normalizer,
                       HotelFilter filter, HotelClassEnricher enricher) {
        this.reader = reader;
        this.normalizer = normalizer;
        this.filter = filter;
        this.enricher = enricher;
    }

    public EtlResult run(String filePath, ParserStrategy strategy) throws IOException {
        long start = System.nanoTime();

        LOG.info("Extract начат для {}", strategy.getFormat());
        reader.setStrategy(strategy);
        List<Hotel> extractedHotels = reader.read(filePath);
        int extracted = extractedHotels.size();
        LOG.info("Extract завершён: {} записей", extracted);

        LOG.info("Transform начат: нормализация адресов");
        int normalized = 0;
        for (Hotel hotel : extractedHotels) {
            if (hotel != null) {
                hotel.setAddress(normalizer.normalize(hotel.getAddress()));
                normalized++;
            }
        }
        LOG.info("Нормализация завершена: обработано записей {}", normalized);

        LOG.info("Фильтрация начата");
        List<Hotel> validHotels = extractedHotels.stream().filter(filter::isValid).toList();
        int remaining = validHotels.size();
        int rejected = extracted - remaining;
        LOG.info("Фильтрация завершена: осталось {}, исключено {}", remaining, rejected);

        LOG.info("Обогащение начато");
        List<Hotel> enrichedHotels = validHotels.stream().map(enricher::enrich).toList();
        int enriched = enrichedHotels.size();
        LOG.info("Обогащение завершено: {} отелей", enriched);
        LOG.info("Transform завершён");

        LOG.info("Формирование результата начато");
        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        EtlResult result = new EtlResult(
                extracted, normalized, remaining, rejected, enriched, durationMs, enrichedHotels);
        LOG.info("Результат сформирован: {} отелей за {} мс", enriched, durationMs);
        return result;
    }
}
