package lab13.etl.reader;

import lab13.model.Hotel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class DataSourceReader {

    private static final Logger LOG = LoggerFactory.getLogger(DataSourceReader.class);

    private ParserStrategy strategy;

    public DataSourceReader(ParserStrategy strategy) {
        setStrategy(strategy);
    }

    public void setStrategy(ParserStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "Нужна стратегия чтения");
    }

    public List<Hotel> read(String filePath) throws IOException {
        LOG.info("Чтение {} в формате {}", filePath, strategy.getFormat());
        return strategy.parse(filePath);
    }
}
