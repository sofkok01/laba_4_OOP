package commands;

import model.products.Product;
import shop.ShopFacade;

public class ShowCatalogCommand implements Command {
    private final ShopFacade shop;

    public ShowCatalogCommand(ShopFacade shop) {
        this.shop = shop;
    }

    @Override
    public void execute() {
        System.out.println("Каталог склада:");
        for (Product p : shop.getCatalog()) {
            System.out.println(String.format("  %s | доступно %d | в резерве %d",
                    p, shop.getAvailableAmount(p.getId()), shop.getReservedAmount(p.getId())));
        }
    }
}
