package handlers;

import commands.Command;
import logging.LogEvent;
import logging.LogLevel;
import logging.LogSource;
import shop.ShopFacade;


public class CommandSender {
    private final CommandHandler chain;
    private final ShopFacade shop;

    public CommandSender(ShopFacade shop) {
        this.shop = shop;
        this.chain = Handlers.buildChain(shop);
    }

    public boolean execute(String input) {
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            return true;
        }
        String lowered = trimmed.toLowerCase();
        if (lowered.equals("exit") || lowered.equals("quit")) {
            return false;
        }

        shop.getLogger().log(new LogEvent(LogLevel.INFO, LogSource.USER, "Команда: " + trimmed));
        try {
            Command command = chain.handle(trimmed, shop);
            if (command == null) {
                System.out.println("Неизвестная команда: \"" + trimmed + "\". Введите help для справки.");
                return true;
            }
            command.execute();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
            shop.getLogger().log(new LogEvent(LogLevel.ERROR, LogSource.ERROR,
                    "Ошибка команды \"" + trimmed + "\": " + e.getMessage()));
        }
        return true;
    }

    public void printHelp() {
        Handlers.printHelp();
    }
}
