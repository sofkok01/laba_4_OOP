package logging;

public interface ILogger {
    void log(LogEvent event); //принять событие

    void write(String formattedLine); //записать событие

    void setFormatter(ILogFormatter formatter); //в каком виде
}
