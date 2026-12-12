package lab13.etl.transform;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AddressNormalizer {

    private static final Logger LOG = LoggerFactory.getLogger(AddressNormalizer.class);

    public String normalize(String address) {
        if (address == null) {
            return null;
        }

        // Метки дома и квартиры распознаются в начале компонента адреса или перед номером.
        String normalized = address.replaceAll("(?U)\\s+", " ").strip()
                .replaceAll("(?iuU)(^|[,;] *)([^,;]*?)\\b(?:улица|ул)\\b\\.?", "$1$2ул.")
                .replaceAll("(?iuU)(^|[,;] *)\\b(?:дом|д)\\b\\.?|\\b(?:дом|д)\\b\\.?(?= *(?:№ *)?\\d)", "$1д.")
                .replaceAll("(?iuU)(^|[,;] *)\\b(?:квартира|кв)\\b\\.?|\\b(?:квартира|кв)\\b\\.?(?= *(?:№ *)?\\d)", "$1кв.");

        if (!address.equals(normalized)) {
            LOG.debug("Адрес нормализован: [{}] → [{}]", address, normalized);
        }
        return normalized;
    }
}
