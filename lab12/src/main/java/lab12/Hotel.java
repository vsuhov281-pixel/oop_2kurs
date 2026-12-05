package lab12;

public class Hotel {

    private long id;
    private final String name;
    private final long cityId;
    private final int stars;
    private final int roomsCount;
    private final double rating;
    private final String hotelCode;

    public Hotel(long id, String name, long cityId,
                 int stars, int roomsCount,
                 double rating, String hotelCode) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Пустое название");
        }

        if (cityId <= 0) {
            throw new IllegalArgumentException("Некорректный ID города");
        }

        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Звёзды: от 1 до 5");
        }

        if (roomsCount <= 0) {
            throw new IllegalArgumentException("Количество номеров > 0");
        }

        if (!Double.isFinite(rating)
                || rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Рейтинг: от 0 до 5");
        }

        if (hotelCode == null || hotelCode.isBlank()) {
            throw new IllegalArgumentException("Пустой код отеля");
        }

        this.id = id;
        this.name = name;
        this.cityId = cityId;
        this.stars = stars;
        this.roomsCount = roomsCount;
        this.rating = rating;
        this.hotelCode = hotelCode;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public long getCityId() {
        return cityId;
    }

    public int getStars() {
        return stars;
    }

    public int getRoomsCount() {
        return roomsCount;
    }

    public double getRating() {
        return rating;
    }

    public String getHotelCode() {
        return hotelCode;
    }

    @Override
    public String toString() {
        return "Hotel{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", cityId=" + cityId +
                ", stars=" + stars +
                ", roomsCount=" + roomsCount +
                ", rating=" + rating +
                ", hotelCode='" + hotelCode + '\'' +
                '}';
    }
}
