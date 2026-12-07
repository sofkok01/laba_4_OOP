package handlers;

import commands.Command;
import shop.ShopFacade;

public class HelpCommand implements Command {
    @Override
    public void execute() {
        Handlers.printHelp();
    }
}
