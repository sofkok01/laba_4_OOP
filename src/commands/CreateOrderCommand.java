package commands;

import handlers.Handlers;
import order.Order;
import shop.ShopFacade;

import java.util.ArrayList;
import java.util.List;

public class CreateOrderCommand implements Command {
    private final ShopFacade shop;
    private final String customerId;
    private final String region;
    private final List<int[]> items;
    private final String deliveryKey;
    private final String[] discountSpec;

    public CreateOrderCommand(ShopFacade shop, String customerId, String region, List<int[]> items) {
        this(shop, customerId, region, items, null, null);
    }

    public CreateOrderCommand(ShopFacade shop, String customerId, String region, List<int[]> items,
                              String deliveryKey, String[] discountSpec) {
        this.shop = shop;
        this.customerId = customerId;
        this.region = region;
        this.items = items;
        this.deliveryKey = deliveryKey;
        this.discountSpec = discountSpec;
    }

    @Override
    public void execute() {
        Order order;
        if (deliveryKey != null) {
            order = shop.createOrder(customerId, region, items, shop.resolveDelivery(deliveryKey));
            System.out.println("Выбрана доставка: " + order.getDeliveryStrategy().getName());
        } else {
            order = shop.createOrder(customerId, region, items);
        }
        if (discountSpec != null) {
            shop.applyDiscount(order.getId(), discountSpec[0],
                    Handlers.parsePositiveInt(discountSpec[1], "Значение скидки"));
            System.out.println("Применена акция: " + discountSpec[0] + " (" + discountSpec[1] + ")");
        }
        System.out.println("Заказ создан: " + order);
        for (int[] req : items) {
            System.out.println("  Резерв товара ID " + req[0] + ": " + req[1]
                    + " шт. (в резерве теперь " + shop.getReservedAmount(req[0]) + ")");
        }
    }
}
