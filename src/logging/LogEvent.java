package logging;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogEvent {
    public static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    public static final DateTimeFormatter TEXT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LocalDateTime timestamp;
    private final LogLevel level;
    private final String source;
    private final String message;

    public LogEvent(LogLevel level, String source, String message) {
        this(LocalDateTime.now(), level, source, message);
    }

    public LogEvent(LocalDateTime timestamp, LogLevel level, String source, String message) {
        if (timestamp == null) {
            throw new IllegalArgumentException("Время события не может быть null");
        }
        if (level == null) {
            throw new IllegalArgumentException("Уровень события не может быть null");
        }
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("Источник события не может быть пустым");
        }
        if (message == null) {
            throw new IllegalArgumentException("Сообщение события не может быть null");
        }
        this.timestamp = timestamp;
        this.level = level;
        this.source = source;
        this.message = message;
    }

    public static String getCurrentTimestamp() {
        return LocalDateTime.now().format(ISO_FORMATTER);
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getIsoTimestamp() {
        return timestamp.format(ISO_FORMATTER);
    }

    public String getPrettyTimestamp() {
        return timestamp.format(TEXT_FORMATTER);
    }

    public LogLevel getLevel() {
        return level;
    }

    public String getSource() {
        return source;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return getIsoTimestamp() + " [" + level + "] [" + source + "] " + message;
    }
}
