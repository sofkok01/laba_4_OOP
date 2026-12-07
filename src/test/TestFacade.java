package test;

import shop.ShopFacade;
import model.products.Product;

import java.util.ArrayList;
import java.util.List;

public class TestFacade {
    public static void main(String[] args) {
        ShopFacade shop = new ShopFacade();
        Product nokiaPhone = TestShopData.nokia();
        shop.addProduct(nokiaPhone);

        List<int[]> items = new ArrayList<>();
        items.add(new int[]{nokiaPhone.getId(), 2});
        shop.createOrder(TestShopData.CUSTOMER, "Москва", items);

        shop.payOrder(1);
        System.out.println("Оплачено: " + shop.getOrder(1).getPaidAmount() + " руб.");

        shop.shipOrder(1);
        shop.deliverOrder(1);
        System.out.println("Статус заказа: " + shop.getOrder(1).getStatus().getDescription());

        System.out.println("Остаток телефонов: " + shop.getAvailableAmount(nokiaPhone.getId()));
        System.out.println("Тест Facade пройден");
    }
}
