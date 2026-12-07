package test;

import logging.ConsoleLogger;
import logging.LoggingProxy;
import logging.LogEvent;
import logging.LogLevel;
import logging.NullLogger;

public class TestLoggingProxy {
    public static void main(String[] args) {
        LoggingProxy proxy = new LoggingProxy(new NullLogger(), new logging.TextFormatter());

        LogEvent event = new LogEvent(LogLevel.INFO, "USER", "add product Smartphone");
        proxy.log(event);

        proxy.setLogger(new ConsoleLogger());
        proxy.log(event);

        proxy.setFormatterFromString("csv");
        proxy.log(event);

        proxy.setFormatterFromString("json");
        proxy.log(event);

        proxy.setLogger(new NullLogger());
        proxy.log(event);
        System.out.println("(выше ничего не должно было напечататься от null логгера)");
    }
}
