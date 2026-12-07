package test;

import delivery.CourierDelivery;
import delivery.DeliveryProxy;
import discount.CashbackDiscount;
import discount.FreeDeliveryDiscount;
import discount.GiftDiscount;
import discount.PrecentageDiscount;
import model.attributes.Price;
import model.attributes.Quantity;
import model.attributes.Weight;
import model.products.Laptop;
import model.products.Product;
import model.products.Tshirt;
import order.Order;
import order.OrderItem;
import order.OrderManager;

public class TestDiscount {
    public static void main(String[] args) {
        OrderManager manager = new OrderManager(new logging.LoggingProxy());
        Order order = manager.createOrder("client_3", "Москва");

        Product laptop = new Laptop("Ноутбук Lenovo", new Price(50000), new Quantity(5), new Weight(1.6));
        Product giftTShirt = new Tshirt("Фирменная футболка", new Price(1500), new Quantity(20), new Weight(0.2));

        order.addItem(laptop, 1);
        order.setDelivery(new DeliveryProxy(new CourierDelivery()));

        //до акцмй
        System.out.println("Стоимость товаров: " + order.getItemsSubtotal());
        System.out.println("Доставка: " + order.getDeliveryCost());
        System.out.println("Итого к оплате: " + order.getFinalTotal());

        // после акций
        order.applyDiscount(new PrecentageDiscount(10));
        order.applyDiscount(new FreeDeliveryDiscount(10000));
        order.applyDiscount(new GiftDiscount(giftTShirt, 20000));
        order.applyDiscount(new CashbackDiscount(5));

        order.applyDiscount(new GiftDiscount(giftTShirt, 20000));

        System.out.println("Состав заказа:");
        for (OrderItem item : order.getItems()) {
            System.out.println("  * " + item);
        }
        System.out.println("Скидка на товары: " + order.getItemsDiscountAmount() + " руб.");
        System.out.println("Доставка: " + order.getDeliveryCost());
        System.out.println("Начисленный кешбэк: " + order.getCashbackEarned() + " бонусов");
        System.out.println("Итого к оплате: " + order.getFinalTotal());

        System.out.println("Бонусы клиента ДО оплаты: " + manager.getCustomerBonusBalance("client_3"));
        order.pay();
        System.out.println("Бонусы клиента ПОСЛЕ оплаты: " + manager.getCustomerBonusBalance("client_3"));
    }
}
