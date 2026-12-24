package aiv.experiment.modular.application.logging.module;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.IThrowableProxy;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.helpers.Transform;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HtmlTableLayout extends LayoutBase<ILoggingEvent> {

    private static final String TABLE_TITLE = "Лог приложения ModuleApp";

    private static final List<String> COLUMN_HEADERS = List.of(
            "Дата и время",
            "Поток",
            "Уровень",
            "Логгер",
            "Сообщение"
    );

    private static final int LOGGER_LEVELS_COUNT = 3;
    private static final String CONTENT_TYPE = "text/html";
    private static final String DATE_PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";
    private static final String PACKAGE_SEPARATOR_REGEX = "\\.";
    private static final char PACKAGE_DELIMITER = '.';
    private static final String LINE_NUMBER_DELIMITER = ":";

    private static final String LEVEL_CLASS_TRACE = "level-TRACE";
    private static final String LEVEL_CLASS_DEBUG = "level-DEBUG";
    private static final String LEVEL_CLASS_INFO = "level-INFO";
    private static final String LEVEL_CLASS_WARN = "level-WARN";
    private static final String LEVEL_CLASS_ERROR = "level-ERROR";

    private static final String FILE_HEADER_TEMPLATE = """
        <!DOCTYPE html>
        <html lang="ru">
        <head>
          <meta charset="UTF-8">
          <title>%s</title>
          <style>
            body {
              font-family: 'JetBrains Mono', Consolas, 'Fira Code', 'Courier New', monospace, Arial, sans-serif;
              margin: 20px;
              color: #1a1a1a;
              font-size: 14px;
            }
            h2 {
              margin-bottom: 16px;
              font-size: 1.4em;
            }
            table {
              width: 100%%;
              border-collapse: separate;
              border-spacing: 0;
              border-top: 1px solid #b8d0d4;
              border-left: 1px solid #b8d0d4;
              font-size: 1em;
            }
            th, td {
              border-right: 1px solid #b8d0d4;
              border-bottom: 1px solid #b8d0d4;
              padding: 6px 8px;
              text-align: left;
              vertical-align: top;
            }
            th:nth-child(-n+4),
            td:nth-child(-n+4) {
              width: 1%%;
              white-space: nowrap;
            }
            th:nth-child(5),
            td:nth-child(5) {
              width: 100%%;
              word-break: break-word;
            }
            th {
              position: sticky;
              top: 0;
              z-index: 1;
              background-color: #1f5c64;
              color: #ffffff;
              font-weight: bold;
              font-size: 0.9em;
              box-shadow: 0 2px 4px rgba(0, 0, 0, 0.15);
            }
            tr:nth-child(odd) {
              background-color: #ffffff;
            }
            tr:nth-child(even) {
              background-color: #eef7f8;
            }
            tr.level-TRACE { color: #595959; }
            tr.level-DEBUG { color: #1a1a1a; }
            tr.level-INFO  { color: #025aa5; }
            tr.level-WARN  { color: #c85a00; }
            tr.level-ERROR { color: #c92a2a; font-weight: bold; }
            pre {
              font-family: inherit;
              margin: 6px 0 0;
              font-size: 0.9em;
              color: inherit;
              font-weight: normal;
              white-space: pre-wrap;
            }
          </style>
        </head>
        <body>
        """;

    private static final String TABLE_TITLE_TEMPLATE = "<h2>%s</h2>\n";
    private static final String TABLE_HEAD_START = "<table>\n  <thead>\n    <tr>\n";
    private static final String HEADER_CELL_TEMPLATE = "      <th>%s</th>\n";
    private static final String TABLE_HEAD_END = "    </tr>\n  </thead>\n  <tbody>\n";

    private static final String ROW_START_TEMPLATE = "    <tr class=\"%s\">\n";
    private static final String CELL_TEMPLATE = "      <td>%s</td>\n";
    private static final String MESSAGE_CELL_START = "      <td>";
    private static final String STACKTRACE_TEMPLATE = "<pre>%s</pre>";
    private static final String MESSAGE_CELL_END = "</td>\n";
    private static final String ROW_END = "    </tr>\n";

    private static final String PRESENTATION_FOOTER = "  </tbody>\n</table>";
    private static final String FILE_FOOTER = "</body>\n</html>\n";

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern(DATE_PATTERN).withZone(ZoneId.systemDefault());

    @Override
    public String getContentType() {
        return CONTENT_TYPE;
    }

    @Override
    public String getFileHeader() {
        return FILE_HEADER_TEMPLATE.formatted(Transform.escapeTags(TABLE_TITLE));
    }

    @Override
    public String getPresentationHeader() {
        StringBuilder sb = new StringBuilder();
        sb.append(TABLE_TITLE_TEMPLATE.formatted(Transform.escapeTags(TABLE_TITLE)));
        sb.append(TABLE_HEAD_START);
        for (String header : COLUMN_HEADERS) {
            sb.append(HEADER_CELL_TEMPLATE.formatted(Transform.escapeTags(header)));
        }
        sb.append(TABLE_HEAD_END);
        return sb.toString();
    }

    @Override
    public String doLayout(ILoggingEvent event) {
        Level level = event.getLevel();
        StringBuilder sb = new StringBuilder(ROW_START_TEMPLATE.formatted(resolveRowCssClass(level)));

        String timestamp = DATE_FORMATTER.format(Instant.ofEpochMilli(event.getTimeStamp()));
        sb.append(CELL_TEMPLATE.formatted(timestamp));

        sb.append(CELL_TEMPLATE.formatted(Transform.escapeTags(event.getThreadName())));

        sb.append(CELL_TEMPLATE.formatted(level.toString()));

        String callerInfo = formatCallerInfo(event);
        sb.append(CELL_TEMPLATE.formatted(Transform.escapeTags(callerInfo)));

        sb.append(MESSAGE_CELL_START).append(Transform.escapeTags(event.getFormattedMessage()));
        IThrowableProxy throwableProxy = event.getThrowableProxy();
        if (throwableProxy != null) {
            String stackTrace = ThrowableProxyUtil.asString(throwableProxy);
            sb.append(STACKTRACE_TEMPLATE.formatted(Transform.escapeTags(stackTrace)));
        }
        sb.append(MESSAGE_CELL_END);

        sb.append(ROW_END);
        return sb.toString();
    }

    private String resolveRowCssClass(Level level) {
        if (level == null) {
            return LEVEL_CLASS_DEBUG;
        }
        int levelInt = level.toInt();
        if (levelInt >= Level.ERROR_INT) {
            return LEVEL_CLASS_ERROR;
        }
        if (levelInt >= Level.WARN_INT) {
            return LEVEL_CLASS_WARN;
        }
        if (levelInt >= Level.INFO_INT) {
            return LEVEL_CLASS_INFO;
        }
        if (levelInt >= Level.DEBUG_INT) {
            return LEVEL_CLASS_DEBUG;
        }
        return LEVEL_CLASS_TRACE;
    }

    private String formatCallerInfo(ILoggingEvent event) {
        try {
            StackTraceElement[] callerData = event.getCallerData();
            if (callerData != null && callerData.length > 0) {
                StackTraceElement ste = callerData[0];
                String shortClassName = shortenPackageName(ste.getClassName());
                int lineNumber = ste.getLineNumber();
                return lineNumber >= 0 ? shortClassName + LINE_NUMBER_DELIMITER + lineNumber : shortClassName;
            }
        } catch (RuntimeException _) {
            // Запасной вариант, если событие создано без LoggerContext
        }
        return shortenPackageName(event.getLoggerName());
    }

    private String shortenPackageName(String fullName) {
        if (fullName == null || fullName.isEmpty()) {
            return "";
        }
        String[] parts = fullName.split(PACKAGE_SEPARATOR_REGEX);
        if (parts.length <= LOGGER_LEVELS_COUNT) {
            return fullName;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = parts.length - LOGGER_LEVELS_COUNT; i < parts.length; i++) {
            if (!sb.isEmpty()) {
                sb.append(PACKAGE_DELIMITER);
            }
            sb.append(parts[i]);
        }
        return sb.toString();
    }

    @Override
    public String getPresentationFooter() {
        return PRESENTATION_FOOTER;
    }

    @Override
    public String getFileFooter() {
        return FILE_FOOTER;
    }
}
