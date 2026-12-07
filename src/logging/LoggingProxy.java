package logging;

import java.io.IOException;

public class LoggingProxy implements ILogger, AutoCloseable {
    private ILogger currentLogger;
    private ILogFormatter formatter;

    public LoggingProxy() {
        this(new NullLogger(), new TextFormatter());
    }

    public LoggingProxy(ILogger initialLogger, ILogFormatter initialFormatter) {
        if (initialLogger == null) {
            throw new IllegalArgumentException("Логгер не может быть null");
        }
        if (initialFormatter == null) {
            throw new IllegalArgumentException("Форматтер не может быть null");
        }
        this.currentLogger = initialLogger;
        this.formatter = initialFormatter;
    }

    public void setLogger(ILogger newLogger) {
        if (newLogger == null) {
            throw new IllegalArgumentException("Логгер не может быть null");
        }
        closeCurrentLogger();
        currentLogger = newLogger;
    }

    public void setLoggerFromString(String type) throws IOException {
        if (type == null) {
            throw new IllegalArgumentException("Тип логгера не может быть null");
        }
        switch (type.toLowerCase()) {
            case "console":
                setLogger(new ConsoleLogger());
                break;
            case "null":
                setLogger(new NullLogger());
                break;
            case "file":
                throw new IllegalArgumentException("Для файлового логгера укажите имя файла: set_logger file <имя_файла>");
            default:
                setLogger(new FileLogger(type));
                break;
        }
    }

    public void setFileLogger(String fileName) throws IOException {
        setLogger(new FileLogger(fileName));
    }

    public void setFormatter(ILogFormatter newFormatter) {
        if (newFormatter == null) {
            throw new IllegalArgumentException("Форматтер не может быть null");
        }
        this.formatter = newFormatter;
        currentLogger.setFormatter(newFormatter);
    }

    public void setFormatterFromString(String type) {
        setFormatter(FormatterFactory.createFormatter(type));
    }

    public ILogger getCurrentLogger() {
        return currentLogger;
    }

    public ILogFormatter getFormatter() {
        return formatter;
    }

    //Реализовать в LoggingProxy метод log(LogEvent event), который вызывает formatter_.format(event) и делегирует запись текущему логгеру
    @Override
    public void log(LogEvent event) {
        currentLogger.write(formatter.format(event));
    }

    @Override
    public void write(String formattedLine) {
        currentLogger.write(formattedLine);
    }

    private void closeCurrentLogger() {
        if (currentLogger instanceof AutoCloseable) {
            try {
                ((AutoCloseable) currentLogger).close();
            } catch (Exception e) {
                System.err.println("Ошибка закрытия предыдущего логгера: " + e.getMessage());
            }
        }
    }

    @Override
    public void close() {
        closeCurrentLogger();
    }
}
