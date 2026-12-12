package lab13.model;

public class Hotel {

    private long id;
    private String name;
    private String city;
    private String address;
    private int stars;
    private int roomsCount;
    private double rating;
    private String hotelClass;

    public Hotel() {
    }

    public Hotel(long id, String name, String city, String address,
                 int stars, int roomsCount, double rating, String hotelClass) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
        this.stars = stars;
        this.roomsCount = roomsCount;
        this.rating = rating;
        this.hotelClass = hotelClass;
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

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public int getRoomsCount() {
        return roomsCount;
    }

    public void setRoomsCount(int roomsCount) {
        this.roomsCount = roomsCount;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getHotelClass() {
        return hotelClass;
    }

    public void setHotelClass(String hotelClass) {
        this.hotelClass = hotelClass;
    }

    @Override
    public String toString() {
        return "Отель{id=" + id
                + ", название='" + name + '\''
                + ", город='" + city + '\''
                + ", адрес='" + address + '\''
                + ", звёзды=" + stars
                + ", номера=" + roomsCount
                + ", рейтинг=" + rating
                + ", класс='" + hotelClass + '\''
                + '}';
    }
}
