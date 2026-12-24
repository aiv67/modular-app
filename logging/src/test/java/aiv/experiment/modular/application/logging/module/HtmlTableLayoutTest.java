package aiv.experiment.modular.application.logging.module;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.LoggingEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class HtmlTableLayoutTest {

    private HtmlTableLayout layout;
    private Logger logger;

    @BeforeEach
    void setUp() {
        LoggerContext context = new LoggerContext();
        logger = context.getLogger("aiv.experiment.modular.application.logging.module.TestClass");
        layout = new HtmlTableLayout();
        layout.setContext(context);
        layout.start();
    }

    @Test
    @DisplayName("Заголовок файла и таблицы содержат корректные теги, стили и названия столбцов")
    void shouldGenerateValidHeadersAndFooters() {
        String fileHeader = layout.getFileHeader();
        String presentationHeader = layout.getPresentationHeader();
        String presentationFooter = layout.getPresentationFooter();
        String fileFooter = layout.getFileFooter();

        assertTrue(fileHeader.contains("<!DOCTYPE html>"));
        assertTrue(fileHeader.contains("<title>Лог приложения ModuleApp</title>"));
        assertTrue(fileHeader.contains("JetBrains Mono"));
        assertTrue(fileHeader.contains("position: sticky;"));

        assertTrue(presentationHeader.contains("<h2>Лог приложения ModuleApp</h2>"));
        assertTrue(presentationHeader.contains("<th>Дата и время</th>"));
        assertTrue(presentationHeader.contains("<th>Поток</th>"));
        assertTrue(presentationHeader.contains("<th>Уровень</th>"));
        assertTrue(presentationHeader.contains("<th>Логгер</th>"));
        assertTrue(presentationHeader.contains("<th>Сообщение</th>"));

        assertEquals("  </tbody>\n</table>", presentationFooter);
        assertEquals("</body>\n</html>\n", fileFooter);
    }

    @ParameterizedTest(name = "Уровень {0} -> класс {1}")
    @CsvSource({
            "TRACE, level-TRACE",
            "DEBUG, level-DEBUG",
            "INFO,  level-INFO",
            "WARN,  level-WARN",
            "ERROR, level-ERROR"
    })
    @DisplayName("Строка получает правильный CSS-класс в зависимости от уровня логирования")
    void shouldAssignCorrectCssClassForLevel(String levelName, String expectedCssClass) {
        Level level = Level.toLevel(levelName);
        LoggingEvent event = createEvent(level, "Тестовое сообщение", null);

        String row = layout.doLayout(event);

        assertTrue(row.contains("<tr class=\"" + expectedCssClass + "\">"),
                "Ожидался класс " + expectedCssClass + " в строке:\n" + row);
        assertTrue(row.contains("<td>" + levelName + "</td>"));
    }

    @Test
    @DisplayName("Столбец 'Логгер' выводит 3 последних уровня из stacktrace с номером строки")
    void shouldFormatCallerDataWithThreeLevelsAndLineNumber() {
        LoggingEvent event = createEvent(Level.INFO, "Проверка callerData", null);
        StackTraceElement[] callerData = {
                new StackTraceElement(
                        "aiv.experiment.modular.application.logging.module.AppLogger",
                        "init",
                        "AppLogger.java",
                        42
                )
        };
        event.setCallerData(callerData);

        String row = layout.doLayout(event);

        assertTrue(row.contains("<td>logging.module.AppLogger:42</td>"),
                "Ожидался сокращённый путь с номером строки, получено:\n" + row);
    }

    @Test
    @DisplayName("Если stacktrace недоступен, имя логгера сокращается до 3 уровней")
    void shouldFallbackToShortenedLoggerNameWhenCallerDataMissing() {
        LoggingEvent event = createEvent(Level.INFO, "Без stacktrace", null);
        event.setCallerData(new StackTraceElement[0]);

        String row = layout.doLayout(event);

        assertTrue(row.contains("<td>logging.module.TestClass</td>"),
                "Ожидалось сокращённое имя логгера, получено:\n" + row);
    }

    @Test
    @DisplayName("HTML-символы в сообщении экранируются, а исключение выводится в теге <pre>")
    void shouldEscapeHtmlAndIncludeExceptionStackTrace() {
        RuntimeException exception = new RuntimeException("Ошибка <критическая>");
        LoggingEvent event = createEvent(Level.ERROR, "Текст с <script>alert(1)</script>", exception);

        String row = layout.doLayout(event);

        assertFalse(row.contains("<script>"));
        assertTrue(row.contains("&lt;script&gt;alert(1)&lt;/script&gt;"));
        assertTrue(row.contains("<pre>java.lang.RuntimeException: Ошибка &lt;критическая&gt;"));
    }

    private LoggingEvent createEvent(Level level, String message, Throwable throwable) {
        LoggingEvent event = new LoggingEvent(
                HtmlTableLayoutTest.class.getName(),
                logger,
                level,
                message,
                throwable,
                null
        );
        event.setTimeStamp(1735000000000L);
        event.setThreadName("main-worker");
        return event;
    }
}
