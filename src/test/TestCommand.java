package test;

import commands.ChangePriceCommand;
import commands.PayOrderCommand;
import commands.Command;
import shop.ShopFacade;

import java.util.ArrayList;
import java.util.List;
import model.products.Product;


public class TestCommand {
    public static void main(String[] args) {
        ShopFacade shop = new ShopFacade();
        Product tshirt = TestShopData.armaniTshirt();
        shop.addProduct(tshirt);
        List<int[]> items = new ArrayList<>();
        items.add(new int[]{tshirt.getId(), 1});
        shop.createOrder(TestShopData.CUSTOMER, "Москва", items);

        Command pay = new PayOrderCommand(shop, 1);
        Command changePrice = new ChangePriceCommand(shop, tshirt.getId(), 17000);

        pay.execute();
        changePrice.execute();

        System.out.println("Заказ оплачен на: " + shop.getOrder(1).getPaidAmount() + " руб.");
        System.out.println("Новая цена футболки: " + shop.getProduct(tshirt.getId()).getPrice());
        System.out.println("Тест Command пройден");
    }
}
