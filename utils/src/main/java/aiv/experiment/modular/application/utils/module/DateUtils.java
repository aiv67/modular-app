package aiv.experiment.modular.application.utils.module;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Утилиты работы с датами.
 *
 * @author Igor
 * @since 22.12.2026
 */
public final class DateUtils {
    private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private DateUtils() {
    }

    public static String getCurrentFormattedDate() {
        return getCurrentFormattedDate(Clock.systemDefaultZone());
    }

    public static String getCurrentFormattedDate(Clock clock) {
        return LocalDateTime.now(clock).format(DEFAULT_FORMATTER);
    }

    public static String getCurrentFormattedDate(ZoneId zoneId) {
        return LocalDateTime.now(zoneId).format(DEFAULT_FORMATTER);
    }
}
