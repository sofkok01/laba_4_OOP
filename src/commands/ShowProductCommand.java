package commands;

import model.products.Product;
import shop.ShopFacade;

public class ShowProductCommand implements Command {
    private final ShopFacade shop;
    private final int productId;

    public ShowProductCommand(ShopFacade shop, int productId) {
        this.shop = shop;
        this.productId = productId;
    }

    @Override
    public void execute() {
        Product p = shop.getProductOrThrow(productId);
        System.out.println(p);
        System.out.println("  Доступно: " + shop.getAvailableAmount(productId)
                + ", в резерве: " + shop.getReservedAmount(productId)
                + ", можно удалить: " + (shop.canRemoveProduct(p) ? "да" : "нет"));
    }
}
