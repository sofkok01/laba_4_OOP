package commands;

import shop.ShopFacade;

public class PayOrderCommand implements Command {
    private final ShopFacade shop;
    private final int orderId;

    public PayOrderCommand(ShopFacade shop, int orderId) {
        this.shop = shop;
        this.orderId = orderId;
    }

    @Override
    public void execute() {
        shop.payOrder(orderId);
        System.out.println("Заказ #" + orderId + " оплачен. Итого к оплате: "
                + shop.getOrder(orderId).getPaidAmount() + " руб.");
    }
}
