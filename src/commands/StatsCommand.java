package commands;

import shop.ShopFacade;

public class StatsCommand implements Command {
    private final ShopFacade shop;
    private final String customerId;

    public StatsCommand(ShopFacade shop, String customerId) {
        this.shop = shop;
        this.customerId = customerId;
    }

    @Override
    public void execute() {
        System.out.println("Выручка магазина: " + shop.getTotalRevenue() + " руб.");
        if (customerId != null) {
            System.out.println("Бонусный баланс клиента " + customerId + ": "
                    + shop.getCustomerBonusBalance(customerId) + " руб.");
        }
    }
}
