package logging;

public class TextFormatter implements ILogFormatter {
    @Override
    public String format(LogEvent event) {
        return "[" + event.getPrettyTimestamp() + "] [" + event.getLevel() + "] [" + event.getSource() + "] "
                + event.getMessage();
    }
}
