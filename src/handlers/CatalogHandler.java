package handlers;

import commands.ChangePriceCommand;
import commands.ChangeQuantityCommand;
import commands.FindProductsCommand;
import commands.RemoveProductCommand;
import commands.Command;
import commands.ShowCatalogCommand;
import commands.ShowProductCommand;
import shop.ShopFacade;

public class CatalogHandler extends CommandHandler {
    @Override
    protected boolean canHandle(String input) {
        String cmd = input.split("\\s+")[0].toLowerCase();
        return cmd.equals("catalog")
                || cmd.equals("product")
                || cmd.equals("find")
                || cmd.equals("price")
                || cmd.equals("qty")
                || cmd.equals("remove");
    }

    @Override
    protected Command process(String input, ShopFacade shop) {
        String[] parts = input.trim().split("\\s+");
        String cmd = parts[0].toLowerCase();
        switch (cmd) {
            case "catalog":
                return new ShowCatalogCommand(shop);
            case "product":
                requireArgs(parts, 2, "product <id>");
                return new ShowProductCommand(shop, Handlers.parsePositiveInt(parts[1], "ID товара"));
            case "find":
                requireArgs(parts, 2, "find <категория>");
                return new FindProductsCommand(shop, parts[1]);
            case "price":
                requireArgs(parts, 3, "price <id> <новая цена>");
                return new ChangePriceCommand(shop,
                        Handlers.parsePositiveInt(parts[1], "ID товара"),
                        Handlers.parseInt(parts[2], "Цена"));
            case "qty":
                requireArgs(parts, 3, "qty <id> <дельта>");
                return new ChangeQuantityCommand(shop,
                        Handlers.parsePositiveInt(parts[1], "ID товара"),
                        Handlers.parseInt(parts[2], "Дельта остатка"));
            case "remove":
                requireArgs(parts, 2, "remove <id>");
                return new RemoveProductCommand(shop, Handlers.parsePositiveInt(parts[1], "ID товара"));
            default:
                return null;
        }
    }

    private void requireArgs(String[] parts, int expected, String usage) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("Ожидается " + (expected - 1)
                    + " аргумент(ов), формат: " + usage);
        }
    }
}
