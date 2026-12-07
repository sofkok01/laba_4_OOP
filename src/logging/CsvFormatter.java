package logging;

public class CsvFormatter implements ILogFormatter {
    @Override
    public String format(LogEvent event) {
        return event.getPrettyTimestamp() + ";"
                + event.getLevel() + ";"
                + event.getSource() + ";"
                + sanitize(event.getMessage());
    }

    private String sanitize(String value) {
        return value.replace(';', ' ').replace('\n', ' ').replace('\r', ' ');
    }
}
