package test;

import handlers.CatalogHandler;
import handlers.CommandHandler;
import handlers.Handlers;
import handlers.OrderHandler;
import handlers.QueryHandler;
import commands.Command;
import shop.ShopFacade;

import java.util.ArrayList;
import java.util.List;
import model.products.Product;


public class TestChain {
    public static void main(String[] args) {
        ShopFacade shop = new ShopFacade();
        Product nokiaPhone = TestShopData.nokia();
        shop.addProduct(nokiaPhone);

        CommandHandler chain = Handlers.buildChain(shop);

        Command c1 = chain.handle("catalog", shop);
        System.out.println("catalog -> " + c1.getClass().getSimpleName());

        List<int[]> items = new ArrayList<>();
        items.add(new int[]{nokiaPhone.getId(), 1});
        shop.createOrder(TestShopData.CUSTOMER, "Москва", items);
        Command c2 = chain.handle("pay 1", shop);
        System.out.println("pay 1 -> " + c2.getClass().getSimpleName());

        Command c3 = chain.handle("stats", shop);
        System.out.println("stats -> " + c3.getClass().getSimpleName());

        Command c4 = chain.handle("blabla", shop);
        System.out.println("blabla -> " + (c4 == null ? "не найдено" : c4.getClass().getSimpleName()));

        c1.execute();
        c2.execute();
    }
}
