package lab13.etl.transform;

import lab13.model.Hotel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HotelFilter {

    private static final Logger LOG = LoggerFactory.getLogger(HotelFilter.class);

    public boolean isValid(Hotel hotel) {
        if (hotel == null) {
            LOG.warn("Исключена пустая запись об отеле");
            return false;
        }

        boolean validStars = hotel.getStars() >= 1 && hotel.getStars() <= 5;
        boolean validRooms = hotel.getRoomsCount() > 0;
        if (!validStars) {
            LOG.warn("Отель {} исключён: звёзды вне диапазона 1–5 ({})", hotel.getId(), hotel.getStars());
        }
        if (!validRooms) {
            LOG.warn("Отель {} исключён: число номеров должно быть больше нуля ({})",
                    hotel.getId(), hotel.getRoomsCount());
        }
        return validStars && validRooms;
    }
}
