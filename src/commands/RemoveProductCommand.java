package commands;

import model.products.Product;
import shop.ShopFacade;

public class RemoveProductCommand implements Command {
    private final ShopFacade shop;
    private final int productId;

    public RemoveProductCommand(ShopFacade shop, int productId) {
        this.shop = shop;
        this.productId = productId;
    }

    @Override
    public void execute() {
        Product p = shop.getProduct(productId);
        if (p == null) {
            throw new IllegalArgumentException("Товар не найден на складе: ID " + productId);
        }
        shop.removeProduct(productId);
        System.out.println("Товар \"" + p.getName() + "\" (ID " + productId + ") снят с продажи");
    }
}
