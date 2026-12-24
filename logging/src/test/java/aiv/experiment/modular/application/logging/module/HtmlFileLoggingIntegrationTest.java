package aiv.experiment.modular.application.logging.module;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.util.LogbackMDCAdapter;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class HtmlFileLoggingIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("При перезапуске старый log.html затирается, а при остановке закрываются HTML-теги")
    void shouldOverwriteLogFileOnRestartAndCloseTagsOnStop() throws IOException {
        Path logFile = tempDir.resolve("log.html");

        // Первый запуск приложения
        runLoggerSession(logFile, "Запись первого запуска");
        String firstRunContent = Files.readString(logFile, StandardCharsets.UTF_8)
                .replace("\r\n", "\n");

        assertTrue(firstRunContent.contains("<!DOCTYPE html>"),
                "Отсутствует заголовок HTML");
        assertTrue(firstRunContent.contains("Запись первого запуска"),
                "Отсутствует запись первого запуска");
        assertTrue(firstRunContent.contains("</table>"),
                "Отсутствует закрывающий тег </table>");
        assertTrue(firstRunContent.contains("</html>"),
                "Отсутствует закрывающий тег </html>");

        // Второй запуск приложения (старый файл должен затереться)
        runLoggerSession(logFile, "Запись второго запуска");
        String secondRunContent = Files.readString(logFile, StandardCharsets.UTF_8)
                .replace("\r\n", "\n");

        assertFalse(secondRunContent.contains("Запись первого запуска"),
                "Старый лог не должен оставаться в файле после перезапуска");
        assertTrue(secondRunContent.contains("Запись второго запуска"),
                "Отсутствует запись второго запуска");
        assertTrue(secondRunContent.contains("</table>"),
                "Отсутствует закрывающий тег </table>");
        assertTrue(secondRunContent.contains("</html>"),
                "Отсутствует закрывающий тег </html>");
    }

    private void runLoggerSession(Path logFile, String message) {
        LoggerContext context = new LoggerContext();
        context.setMDCAdapter(new LogbackMDCAdapter());
        context.reset();

        HtmlTableLayout layout = new HtmlTableLayout();
        layout.setContext(context);
        layout.start();

        FileAppender<ILoggingEvent> fileAppender = new FileAppender<>();
        fileAppender.setContext(context);
        fileAppender.setFile(logFile.toString());
        fileAppender.setAppend(false);

        LayoutWrappingEncoder<ILoggingEvent> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(context);
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setLayout(layout);

        fileAppender.setEncoder(encoder);
        encoder.start();
        fileAppender.start();

        Logger logger = context.getLogger("aiv.experiment.modular.application.Main");
        logger.setAdditive(false);
        logger.setLevel(Level.TRACE);
        logger.addAppender(fileAppender);

        logger.info(message);

        fileAppender.stop();
        encoder.stop();
        layout.stop();
        context.stop();
    }
}
