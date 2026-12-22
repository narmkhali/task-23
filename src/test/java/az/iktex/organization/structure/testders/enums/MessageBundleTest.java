package az.iktex.organization.structure.testders.enums;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageBundleTest {

    private static final List<String> FILES = List.of(
            "/i18n/messages.properties", "/i18n/messages_en.properties", "/i18n/messages_ru.properties");

    @Test
    void everyErrorKeyExistsInAllBundles() throws IOException {
        for (String file : FILES) {
            Properties bundle = load(file);
            for (ErrorCode errorCode : ErrorCode.values()) {
                assertTrue(bundle.containsKey(errorCode.getMessageKey()), file + ": " + errorCode.getMessageKey());
            }
        }
    }

    @Test
    void errorCodesAreUnique() {
        long unique = Arrays.stream(ErrorCode.values()).map(ErrorCode::getCode).distinct().count();
        assertEquals(ErrorCode.values().length, unique);
    }

    private Properties load(String file) throws IOException {
        try (Reader reader = new InputStreamReader(getClass().getResourceAsStream(file), StandardCharsets.UTF_8)) {
            Properties properties = new Properties();
            properties.load(reader);
            return properties;
        }
    }
}
