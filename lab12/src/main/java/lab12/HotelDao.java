package lab12;

import java.sql.SQLException;
import java.util.List;

public interface HotelDao {

    int batchInsert(List<Hotel> hotels)
            throws SQLException;

    int insertRowByRow(List<Hotel> hotels)
            throws SQLException;

    Hotel saveOrUpdate(Hotel hotel)
            throws SQLException;

    long countByCity(long cityId)
            throws SQLException;
}
