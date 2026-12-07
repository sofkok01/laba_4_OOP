package logging;

public class FormatterFactory {
    public static ILogFormatter createFormatter(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Тип форматтера не может быть null");
        }
        switch (type.toLowerCase()) {
            case "text":
                return new TextFormatter();
            case "json":
                return new JsonFormatter();
            case "csv":
                return new CsvFormatter();
            default:
                throw new IllegalArgumentException("Неизвестный формат: " + type + " (доступно: text, json, csv)");
        }
    }
}
