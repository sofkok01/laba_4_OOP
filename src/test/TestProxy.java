package test;

import logging.ConsoleLogger;
import logging.LoggingProxy;
import logging.LogEvent;
import logging.LogLevel;
import logging.NullLogger;
import model.attributes.Price;
import model.attributes.Quantity;
import model.attributes.Weight;
import model.products.Product;
import order.Order;
import shop.ShopFacade;
import storage.Warehouse;

import java.util.ArrayList;
import java.util.List;

public class TestProxy {
    public static void main(String[] args) {
        ShopFacade shop = new ShopFacade();
        Product phone = TestShopData.nokia();
        shop.addProduct(phone);
        List<int[]> items = new ArrayList<>();
        items.add(new int[]{phone.getId(), 1});

        System.out.println(phone);
        Order order = shop.createOrder(TestShopData.CUSTOMER, "Москва", items);
        System.out.println(order);
        Warehouse warehouse = new Warehouse(20);
        System.out.println(warehouse);
    }
}
