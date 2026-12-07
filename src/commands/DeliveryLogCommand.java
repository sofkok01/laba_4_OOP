package commands;

import shop.ShopFacade;

public class DeliveryLogCommand implements Command {
    private final ShopFacade shop;

    public DeliveryLogCommand(ShopFacade shop) {
        this.shop = shop;
    }

    @Override
    public void execute() {
        System.out.println("Журнал прокси доставки:");
        shop.printDeliveryLog();
    }
}
