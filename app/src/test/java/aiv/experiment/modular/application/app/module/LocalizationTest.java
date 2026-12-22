package aiv.experiment.modular.application.app.module;

import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Проверка локализации (модульный тест без запуска окна)
 *
 * @author Igor
 * @since 22.12.2026
 */
public class LocalizationTest {
    private static final String BUNDLE_NAME = "aiv.experiment.modular.application.app.module.strings.messages";

    @Test
    void bundlesShouldHaveIdenticalKeys() {
        ResourceBundle ruBundle = ResourceBundle.getBundle(BUNDLE_NAME, Locale.of("ru"));
        ResourceBundle enBundle = ResourceBundle.getBundle(BUNDLE_NAME, Locale.of("en"));

        Set<String> ruKeys = ruBundle.keySet();
        Set<String> enKeys = enBundle.keySet();

        assertFalse(ruKeys.isEmpty(), "Русский словарь не должен быть пустым");
        assertEquals(ruKeys, enKeys, "Наборы ключей в русском и английском словарях должны совпадать");
    }

    @Test
    void bundlesShouldNotContainBlankValues() {
        for (String lang : new String[]{"ru", "en"}) {
            ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_NAME, Locale.of(lang));
            for (String key : bundle.keySet()) {
                String value = bundle.getString(key);
                assertNotNull(value, "Значение для ключа '" + key + "' (" + lang + ") равно null");
                assertFalse(value.isBlank(), "Значение для ключа '" + key + "' (" + lang + ") пустое");
            }
        }
    }
}
