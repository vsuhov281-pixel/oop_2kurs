package lab13.etl.pipeline;

import lab13.model.Hotel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EtlResult {

    private final int extracted;
    private final int normalized;
    private final int filtered;
    private final int rejected;
    private final int enriched;
    private final long durationMs;
    private final List<Hotel> hotels;

    public EtlResult(int extracted, int normalized, int filtered, int rejected,
                     int enriched, long durationMs, List<Hotel> hotels) {
        this.extracted = extracted;
        this.normalized = normalized;
        this.filtered = filtered;
        this.rejected = rejected;
        this.enriched = enriched;
        this.durationMs = durationMs;
        this.hotels = List.copyOf(hotels);
    }

    public int getExtracted() {
        return extracted;
    }

    public int getNormalized() {
        return normalized;
    }

    public int getFiltered() {
        return filtered;
    }

    public int getRejected() {
        return rejected;
    }

    public int getEnriched() {
        return enriched;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public List<Hotel> getHotels() {
        return hotels;
    }

    public Map<String, Long> getClassStats() {
        return hotels.stream().collect(Collectors.groupingBy(
                Hotel::getHotelClass, LinkedHashMap::new, Collectors.counting()));
    }

    @Override
    public String toString() {
        return "Извлечено: " + extracted
                + ", нормализовано: " + normalized
                + ", осталось после фильтрации: " + filtered
                + ", исключено: " + rejected
                + ", обогащено: " + enriched
                + ", время: " + durationMs + " мс"
                + ", статистика по классам: " + getClassStats();
    }
}
