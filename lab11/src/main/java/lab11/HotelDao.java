package lab11;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface HotelDao {

    Hotel save(Hotel hotel) throws SQLException;

    Optional<Hotel> findById(int id) throws SQLException;

    List<Hotel> findAll() throws SQLException;

    List<Hotel> findByCity(String city) throws SQLException;

    boolean updateRating(int id, double rating) throws SQLException;

    boolean deleteById(int id) throws SQLException;

    int batchInsert(List<Hotel> hotels) throws SQLException;
}
