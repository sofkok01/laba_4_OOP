package handlers;

import commands.ApplyDiscountCommand;
import commands.DeliveryLogCommand;
import commands.Command;
import commands.ShowOrdersCommand;
import commands.StatsCommand;
import shop.ShopFacade;

public class QueryHandler extends CommandHandler {
    protected boolean canHandle(String input) {
        String cmd = input.split("\\s+")[0].toLowerCase();
        return cmd.equals("discount")
                || cmd.equals("orders")
                || cmd.equals("stats")
                || cmd.equals("deliverylog");
    }

    @Override
    protected Command process(String input, ShopFacade shop) {
        String[] parts = input.trim().split("\\s+");
        String cmd = parts[0].toLowerCase();
        switch (cmd) {
            case "discount":
                requireArgs(parts, 4, "discount <id заказа> <percent|gift|freedelivery|cashback> <значение>");
                return new ApplyDiscountCommand(shop,
                        Handlers.parsePositiveInt(parts[1], "ID заказа"),
                        parts[2],
                        Handlers.parseInt(parts[3], "Значение скидки"));
            case "orders":
                return new ShowOrdersCommand(shop);
            case "deliverylog":
                return new DeliveryLogCommand(shop);
            case "stats":
                if (parts.length == 1) {
                    return new StatsCommand(shop, null);
                }
                requireArgs(parts, 2, "stats [клиент]");
                return new StatsCommand(shop, parts[1]);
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
