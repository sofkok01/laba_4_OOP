package commands;

import shop.ShopFacade;

public class ShowOrderCommand implements Command {
    private final ShopFacade shop;
    private final int orderId;

    public ShowOrderCommand(ShopFacade shop, int orderId) {
        this.shop = shop;
        this.orderId = orderId;
    }

    @Override
    public void execute() {
        System.out.println("Заказ #" + orderId + ":");
        shop.printOrderDetails(orderId);
    }
}
