package aiv.experiment.modular.application.logging.module;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тест класса логирования.
 *
 * @author Igor
 * @since 22.12.2026
 */
public class AppLoggerTest {
    private Thread.UncaughtExceptionHandler previousHandler;
    private ListAppender<ILoggingEvent> listAppender;
    private Logger uncaughtLogger;

    @BeforeEach
    void setUp() {
        previousHandler = Thread.getDefaultUncaughtExceptionHandler();

        // Подключаем перехватчик логов в память к логгеру "UncaughtException"
        uncaughtLogger = (Logger) LoggerFactory.getLogger("UncaughtException");
        listAppender = new ListAppender<>();
        listAppender.start();
        uncaughtLogger.addAppender(listAppender);
    }

    @AfterEach
    void tearDown() {
        // Возвращаем исходный обработчик исключений и отключаем тестовый аппендер
        Thread.setDefaultUncaughtExceptionHandler(previousHandler);
        uncaughtLogger.detachAppender(listAppender);
        listAppender.stop();
    }

    @Test
    void shouldReturnLoggerWithExpectedClassName() {
        org.slf4j.Logger logger = AppLogger.getLogger(AppLoggerTest.class);

        assertNotNull(logger, "Логгер не должен быть null");
        assertEquals(AppLoggerTest.class.getName(), logger.getName());
    }

    @Test
    void shouldLogUncaughtExceptionFromBackgroundThread() throws InterruptedException {
        AppLogger.setupUncaughtExceptionHandler();

        RuntimeException expectedException = new RuntimeException("Тестовый сбой потока");
        Thread failingThread = new Thread(() -> {
            throw expectedException;
        }, "worker-test-thread");

        failingThread.start();
        failingThread.join(2000);

        assertFalse(listAppender.list.isEmpty(), "Необработанное исключение должно быть записано в лог");

        ILoggingEvent event = listAppender.list.getFirst();
        assertEquals(Level.ERROR, event.getLevel());
        assertTrue(event.getFormattedMessage().contains("worker-test-thread"));
        assertNotNull(event.getThrowableProxy());
        assertEquals("Тестовый сбой потока", event.getThrowableProxy().getMessage());
    }
}
