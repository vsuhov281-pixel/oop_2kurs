package lab11;

public class Hotel {

    private int id;
    private String name;
    private String city;
    private int stars;
    private int roomsCount;
    private double rating;
    private String phone;

    public Hotel(int id, String name, String city, int stars,
                 int roomsCount, double rating, String phone) {
        setId(id);
        setName(name);
        setCity(city);
        setStars(stars);
        setRoomsCount(roomsCount);
        setRating(rating);
        setPhone(phone);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("Идентификатор не может быть отрицательным");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название отеля не может быть пустым");
        }
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Город не может быть пустым");
        }
        this.city = city;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Количество звёзд должно быть от 1 до 5");
        }
        this.stars = stars;
    }

    public int getRoomsCount() {
        return roomsCount;
    }

    public void setRoomsCount(int roomsCount) {
        if (roomsCount <= 0) {
            throw new IllegalArgumentException("Количество номеров должно быть больше нуля");
        }
        this.roomsCount = roomsCount;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        validateRating(rating);
        this.rating = rating;
    }

    static void validateRating(double rating) {
        if (!Double.isFinite(rating) || rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Рейтинг должен быть конечным числом от 0 до 5");
        }
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Телефон отеля не может быть пустым");
        }
        this.phone = phone;
    }

    @Override
    public String toString() {
        return "Отель [идентификатор=" + id
                + ", название=" + name
                + ", город=" + city
                + ", звёзды=" + stars
                + ", номера=" + roomsCount
                + ", рейтинг=" + rating
                + ", телефон=" + phone + "]";
    }
}
