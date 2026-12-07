package commands;

import shop.ShopFacade;

public class DeliverOrderCommand implements Command {
    private final ShopFacade shop;
    private final int orderId;

    public DeliverOrderCommand(ShopFacade shop, int orderId) {
        this.shop = shop;
        this.orderId = orderId;
    }

    @Override
    public void execute() {
        shop.deliverOrder(orderId);
        System.out.println("Заказ #" + orderId + " доставлен");
    }
}
