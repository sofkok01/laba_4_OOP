package handlers;

import commands.Command;
import logging.LoggingProxy;
import shop.ShopFacade;

public class LoggingHandler extends CommandHandler {
    @Override
    protected boolean canHandle(String input) {
        String cmd = input.split("\\s+")[0].toLowerCase();
        return cmd.equals("set_logger") || cmd.equals("set_format");
    }

    @Override
    protected Command process(String input, ShopFacade shop) {
        String[] parts = input.trim().split("\\s+");
        String cmd = parts[0].toLowerCase();
        LoggingProxy logger = shop.getLogger();
        if (cmd.equals("set_logger")) {
            if (parts.length == 2 && parts[1].equalsIgnoreCase("console")) {
                return () -> {
                    try {
                        logger.setLoggerFromString("console");
                    } catch (java.io.IOException e) {
                        throw new IllegalStateException("Не удалось переключить логгер: " + e.getMessage());
                    }
                };
            }
            if (parts.length == 2 && parts[1].equalsIgnoreCase("null")) {
                return () -> {
                    try {
                        logger.setLoggerFromString("null");
                    } catch (java.io.IOException e) {
                        throw new IllegalStateException("Не удалось переключить логгер: " + e.getMessage());
                    }
                };
            }
            if (parts.length == 3 && parts[1].equalsIgnoreCase("file")) {
                String fileName = parts[2];
                return () -> {
                    try {
                        logger.setFileLogger(fileName);
                    } catch (java.io.IOException e) {
                        throw new IllegalStateException("Не удалось открыть файл лога: " + fileName
                                + " (" + e.getMessage() + ")");
                    }
                };
            }
            throw new IllegalArgumentException("Формат: set_logger <console|null|file <имя_файла>>");
        }
        if (parts.length == 2) {
            String format = parts[1];
            return () -> logger.setFormatterFromString(format);
        }
        throw new IllegalArgumentException("Формат: set_format <text|json|csv>");
    }
}
