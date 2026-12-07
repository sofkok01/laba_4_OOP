package logging;

import java.io.PrintStream;

public class ConsoleLogger implements ILogger {
    private final PrintStream out;
    private ILogFormatter formatter;

    public ConsoleLogger() {
        this(System.out);
    }

    public ConsoleLogger(PrintStream out) {
        if (out == null) {
            throw new IllegalArgumentException("Поток вывода не может быть null");
        }
        this.out = out;
        this.formatter = new TextFormatter();
    }

    @Override
    public void log(LogEvent event) {
        out.println(formatter.format(event));
    }

    @Override
    public void write(String formattedLine) {
        out.println(formattedLine);
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
        if (formatter == null) {
            throw new IllegalArgumentException("Форматтер не может быть null");
        }
        this.formatter = formatter;
    }
}
