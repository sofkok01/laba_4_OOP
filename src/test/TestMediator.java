package test;

import shop.ShopFacade;

import java.util.ArrayList;
import java.util.List;
import model.products.Product;


public class TestMediator {
    public static void main(String[] args) {
        ShopFacade shop = new ShopFacade();
        Product milk = TestShopData.milk();
        Product yogurt = TestShopData.yogurt();
        shop.addProduct(milk);
        shop.addProduct(yogurt);

        //резерв двух позиций при создании заказа
        List<int[]> items = new ArrayList<>();
        items.add(new int[]{milk.getId(), 3});
        items.add(new int[]{yogurt.getId(), 2});
        shop.createOrder(TestShopData.CUSTOMER, "Москва", items);
        System.out.println("После заказа: молоко доступно " + shop.getAvailableAmount(milk.getId())
                + ", в резерве " + shop.getReservedAmount(milk.getId()));

        //отмена освобождает резерв
        shop.cancelOrder(1);
        System.out.println("После отмены: молоко доступно " + shop.getAvailableAmount(milk.getId())
                + ", в резерве " + shop.getReservedAmount(milk.getId()));

        //отказ при нехватке
        List<int[]> tooMany = new ArrayList<>();
        tooMany.add(new int[]{milk.getId(), 5});
        tooMany.add(new int[]{yogurt.getId(), 100});
        try {
            shop.createOrder(TestShopData.CUSTOMER, "Сочи", tooMany);
        } catch (IllegalStateException e) {
            System.out.println("Ожидаемый отказ: " + e.getMessage());
        }
        System.out.println("После отката: молоко доступно " + shop.getAvailableAmount(milk.getId())
                + ", в резерве " + shop.getReservedAmount(milk.getId()));

        //списание при отправке
        List<int[]> again = new ArrayList<>();
        again.add(new int[]{milk.getId(), 2});
        shop.createOrder(TestShopData.CUSTOMER, "Москва", again);
        shop.payOrder(2);
        shop.shipOrder(2);
        System.out.println("После отправки: молоко остаток " + milk.getQuantity().getValue()
                + ", в резерве " + shop.getReservedAmount(milk.getId()));
        System.out.println("Тест Mediator пройден");
    }
}
