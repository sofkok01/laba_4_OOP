package commands;

import shop.ShopFacade;

public class ShipOrderCommand implements Command {
    private final ShopFacade shop;
    private final int orderId;

    public ShipOrderCommand(ShopFacade shop, int orderId) {
        this.shop = shop;
        this.orderId = orderId;
    }

    @Override
    public void execute() {
        shop.shipOrder(orderId);
        System.out.println("Заказ #" + orderId + " отправлен покупателю, резерв списан");
    }
}
