package commands;

import order.Order;
import shop.ShopFacade;

import java.util.List;

public class ShowOrdersCommand implements Command {
    private final ShopFacade shop;

    public ShowOrdersCommand(ShopFacade shop) {
        this.shop = shop;
    }

    @Override
    public void execute() {
        List<Order> orders = shop.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("Заказов пока нет");
            return;
        }
        System.out.println("Все заказы (" + orders.size() + "):");
        for (Order o : orders) {
            System.out.println("  " + o);
        }
    }
}
