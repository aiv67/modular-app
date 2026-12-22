package aiv.experiment.modular.application.logging.module;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Класс логирования.
 *
 * @author Igor
 * @since 22.12.2026
 */
public final class AppLogger {

    private AppLogger() {
    }

    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }

    public static void setupUncaughtExceptionHandler() {
        Logger uncaughtLogger = LoggerFactory.getLogger("UncaughtException");
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) ->
            uncaughtLogger.error("Необработанное исключение в потоке '{}'", thread.getName(), throwable)
        );
    }
}
