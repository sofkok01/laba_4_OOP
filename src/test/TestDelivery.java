package test;

import delivery.CourierDelivery;
import delivery.DeliveryProxy;
import delivery.PostDelivery;
import model.attributes.Price;
import model.attributes.Quantity;
import model.attributes.Weight;
import model.products.Laptop;
import model.products.Product;
import order.Order;
import order.OrderManager;

public class TestDelivery {
    public static void main(String[] args) {
        OrderManager manager = new OrderManager(new logging.LoggingProxy());
        Order order = manager.createOrder("client_2", "Санкт-Петербург");

        Product heavyLaptop = new Laptop("Игровой ноутбук", new Price(90000), new Quantity(10), new Weight(6.0));
        order.addItem(heavyLaptop, 1);

        DeliveryProxy courierProxy = new DeliveryProxy(new CourierDelivery());
        order.setDelivery(courierProxy);

        System.out.println("Стоимость доставки: " + order.getDeliveryCost());
        //повторный
        System.out.println("Стоимость доставки: " + order.getDeliveryCost());

        order.addItem(heavyLaptop, 1);
        System.out.println("Новый вес заказа: " + order.getTotalWeight());
        System.out.println("Стоимость доставки: " + order.getDeliveryCost());

        DeliveryProxy postProxy = new DeliveryProxy(new PostDelivery());
        try {
            order.setDelivery(postProxy);
        } catch (IllegalStateException e) {
            System.out.println("Ожидаемый отказ: " + e.getMessage());
        }

        //логирование
        for (String logEntry : courierProxy.getLogs()) {
            System.out.println(logEntry);
        }
    }
}
