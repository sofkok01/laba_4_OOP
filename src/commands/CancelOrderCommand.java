package commands;

import shop.ShopFacade;

public class CancelOrderCommand implements Command {
    private final ShopFacade shop;
    private final int orderId;

    public CancelOrderCommand(ShopFacade shop, int orderId) {
        this.shop = shop;
        this.orderId = orderId;
    }

    @Override
    public void execute() {
        shop.cancelOrder(orderId);
        System.out.println("Заказ #" + orderId + " отменён");
    }
}
