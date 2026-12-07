package commands;

import shop.ShopFacade;

public class ChangePriceCommand implements Command {
    private final ShopFacade shop;
    private final int productId;
    private final int newPrice;

    public ChangePriceCommand(ShopFacade shop, int productId, int newPrice) {
        this.shop = shop;
        this.productId = productId;
        this.newPrice = newPrice;
    }

    @Override
    public void execute() {
        shop.changePrice(productId, newPrice);
        System.out.println("Цена товара ID " + productId + " изменена на " + newPrice
                + " руб., кеш доставки очищен");
    }
}
