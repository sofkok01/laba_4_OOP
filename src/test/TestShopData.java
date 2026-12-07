package test;

import model.attributes.Price;
import model.attributes.Quantity;
import model.attributes.Weight;
import model.products.Milk;
import model.products.Product;
import model.products.Smartphone;
import model.products.Tshirt;

/**
 * Общие данные для тестов паттернов лабы 3.
 * Все тесты используют один и тот же набор товаров и одного клиента.
 */
public final class TestShopData {
    public static final String CUSTOMER = "ivanov";

    public static Product nokia() {
        return new Smartphone("Нокия", new Price(3000), new Quantity(10), new Weight(0.512));
    }

    public static Product milk() {
        return new Milk("Молоко Простоквашино", new Price(90), new Quantity(20), new Weight(0.9));
    }

    public static Product yogurt() {
        return new Milk("Йогурт Чудо", new Price(60), new Quantity(20), new Weight(0.2));
    }

    public static Product armaniTshirt() {
        return new Tshirt("Футболка Армани", new Price(15000), new Quantity(5), new Weight(0.2));
    }

    private TestShopData() {
    }
}
