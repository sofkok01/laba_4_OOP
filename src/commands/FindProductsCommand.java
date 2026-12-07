package commands;

import model.products.Product;
import shop.ShopFacade;

import java.util.List;

public class FindProductsCommand implements Command {
    private final ShopFacade shop;
    private final String category;

    public FindProductsCommand(ShopFacade shop, String category) {
        this.shop = shop;
        this.category = category;
    }

    @Override
    public void execute() {
        List<Product> found = shop.findByCategory(category);
        if (found.isEmpty()) {
            System.out.println("Товары категории \"" + category + "\" не найдены");
            return;
        }
        System.out.println("Найдено " + found.size() + " шт. в категории \"" + category + "\":");
        for (Product p : found) {
            System.out.println("  " + p);
        }
    }
}
