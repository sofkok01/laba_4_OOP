package handlers;

import commands.Command;
import shop.ShopFacade;

public class HelpHandler extends CommandHandler {
    @Override
    protected boolean canHandle(String input) {
        return input.split("\\s+")[0].toLowerCase().equals("help");
    }

    @Override
    protected Command process(String input, ShopFacade shop) {
        return new HelpCommand();
    }
}
