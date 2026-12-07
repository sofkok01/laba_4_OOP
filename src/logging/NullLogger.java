package logging;

public class NullLogger implements ILogger {
    @Override
    public void log(LogEvent event) {
    }

    @Override
    public void write(String formattedLine) {
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
    }
}
