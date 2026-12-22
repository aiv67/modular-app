package aiv.experiment.modular.application.utils.module;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тест утилит работы с датами.
 *
 * @author Igor
 * @since 22.12.2026
 */
public class DateUtilsTest {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    @Test
    void shouldReturnCurrentDateInExpectedFormat() {
        String formattedDate = DateUtils.getCurrentFormattedDate();

        assertNotNull(formattedDate, "Строка с датой не должна быть null");
        assertDoesNotThrow(() -> LocalDateTime.parse(formattedDate, FORMATTER),
            "Дата должна соответствовать формату dd.MM.yyyy HH:mm:ss");
    }

    @Test
    void shouldFormatFixedClockCorrectly() {
        ZoneId zone = ZoneId.of("Europe/Moscow");
        Instant fixedInstant = Instant.parse("2026-12-22T15:30:45Z"); // 18:30:45 по Москве (UTC+3)
        Clock fixedClock = Clock.fixed(fixedInstant, zone);

        assertEquals("22.12.2026 18:30:45", DateUtils.getCurrentFormattedDate(fixedClock));
        assertDoesNotThrow(() -> LocalDateTime.parse(DateUtils.getCurrentFormattedDate(zone), FORMATTER));
    }
}
