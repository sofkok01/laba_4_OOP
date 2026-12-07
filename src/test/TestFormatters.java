package test;

import logging.CsvFormatter;
import logging.JsonFormatter;
import logging.LogEvent;
import logging.LogLevel;
import logging.TextFormatter;

import java.time.LocalDateTime;

public class TestFormatters {
    public static void main(String[] args) {
        LogEvent event = new LogEvent(
                LocalDateTime.of(2026, 12, 6, 14, 23, 1),
                LogLevel.INFO,
                "USER",
                "add product Smartphone"
        );

        System.out.println(new TextFormatter().format(event));
        System.out.println(new JsonFormatter().format(event));
        System.out.println(new CsvFormatter().format(event));

        LogEvent now = new LogEvent(LogLevel.INFO, "USER", "настоящее время");
        System.out.println(LogEvent.getCurrentTimestamp());
        System.out.println(new TextFormatter().format(now));
    }
}
