package handlers;

import commands.Command;
import shop.ShopFacade;


public abstract class CommandHandler {
    private CommandHandler next;

    public CommandHandler linkWith(CommandHandler next) {
        this.next = next;
        return next;
    }

    public Command handle(String input, ShopFacade shop) {
        if (canHandle(input)) {
            return process(input, shop);
        }
        if (next != null) {
            return next.handle(input, shop);
        }
        return null;
    }

    protected abstract boolean canHandle(String input);

    protected abstract Command process(String input, ShopFacade shop);
}