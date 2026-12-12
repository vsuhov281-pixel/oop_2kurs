package lab13.etl.reader;

import lab13.model.Hotel;

import java.io.IOException;
import java.util.List;

public interface ParserStrategy {

    List<Hotel> parse(String filePath) throws IOException;

    String getFormat();
}
