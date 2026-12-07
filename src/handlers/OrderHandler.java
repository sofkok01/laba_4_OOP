package handlers;

import commands.CancelOrderCommand;
import commands.CreateOrderCommand;
import commands.DeliverOrderCommand;
import commands.PayOrderCommand;
import commands.ShipOrderCommand;
import commands.Command;
import commands.ShowOrderCommand;
import shop.ShopFacade;

import java.util.ArrayList;
import java.util.List;

public class OrderHandler extends CommandHandler {
    @Override
    protected boolean canHandle(String input) {
        String cmd = input.split("\\s+")[0].toLowerCase();
        return cmd.equals("order")
                || cmd.equals("pay")
                || cmd.equals("ship")
                || cmd.equals("cancel")
                || cmd.equals("deliver")
                || cmd.equals("orderinfo");
    }

    @Override
    protected Command process(String input, ShopFacade shop) {
        String[] parts = input.trim().split("\\s+");
        String cmd = parts[0].toLowerCase();
        switch (cmd) {
            case "order":
                return parseCreateOrder(parts, shop);
            case "pay":
                requireArgs(parts, 2, "pay <id заказа>");
                return new PayOrderCommand(shop, Handlers.parsePositiveInt(parts[1], "ID заказа"));
            case "ship":
                requireArgs(parts, 2, "ship <id заказа>");
                return new ShipOrderCommand(shop, Handlers.parsePositiveInt(parts[1], "ID заказа"));
            case "cancel":
                requireArgs(parts, 2, "cancel <id заказа>");
                return new CancelOrderCommand(shop, Handlers.parsePositiveInt(parts[1], "ID заказа"));
            case "deliver":
                requireArgs(parts, 2, "deliver <id заказа>");
                return new DeliverOrderCommand(shop, Handlers.parsePositiveInt(parts[1], "ID заказа"));
            case "orderinfo":
                requireArgs(parts, 2, "orderinfo <id заказа>");
                return new ShowOrderCommand(shop, Handlers.parsePositiveInt(parts[1], "ID заказа"));
            default:
                return null;
        }
    }

    private Command parseCreateOrder(String[] parts, ShopFacade shop) {
        if (parts.length < 4) {
            throw new IllegalArgumentException(
                    "Ожидается 3 аргумента, формат: order <клиент> <регион> <id>:<кол-во>[,...]"
                            + " [delivery=courier|post|pickup] [discount=<тип>:<значение>]");
        }
        String customerId = parts[1];
        String region = parts[2];
        String deliveryKey = null;
        String[] discountSpec = null;
        List<int[]> items = new ArrayList<>();
        for (int i = 3; i < parts.length; i++) {
            String token = parts[i];
            if (token.toLowerCase().startsWith("delivery=")) {
                if (deliveryKey != null) {
                    throw new IllegalArgumentException("Способ доставки указан дважды");
                }
                deliveryKey = token.substring("delivery=".length());
            } else if (token.toLowerCase().startsWith("discount=")) {
                if (discountSpec != null) {
                    throw new IllegalArgumentException("Скидка указана дважды");
                }
                String[] kv = token.substring("discount=".length()).split(":");
                if (kv.length != 2) {
                    throw new IllegalArgumentException("Скидка должна быть в формате discount=<percent|gift|freedelivery|cashback>:<значение>");
                }
                discountSpec = kv;
            } else if (token.contains(":")) {
                String[] kv = token.split(":");
                if (kv.length != 2) {
                    throw new IllegalArgumentException("Позиция должна быть в формате id:количество — \"" + token + "\"");
                }
                items.add(new int[]{
                        Handlers.parsePositiveInt(kv[0], "ID товара"),
                        Handlers.parsePositiveInt(kv[1], "Количество")
                });
            } else {
                throw new IllegalArgumentException("Неизвестный аргумент: \"" + token + "\"");
            }
        }
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Заказ не может быть пустым: укажите позиции в формате id:количество");
        }
        return new CreateOrderCommand(shop, customerId, region, items, deliveryKey, discountSpec);
    }

    private void requireArgs(String[] parts, int expected, String usage) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("Ожидается " + (expected - 1)
                    + " аргумент(ов), формат: " + usage);
        }
    }
}
