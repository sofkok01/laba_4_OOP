package test;

import delivery.DeliveryStrategy;
import model.attributes.Price;
import model.attributes.Quantity;
import model.attributes.Weight;
import model.products.Laptop;
import model.products.Product;
import order.Order;
import order.OrderEvent;
import order.OrderManager;
import order.OrderObserver;

public class TestObserver {

    static class ConsoleObserver implements OrderObserver {
        @Override
        public void onOrderChanged(OrderEvent event) {
            System.out.println("УВЕДОМЛЕНИЕ: " + event);
        }
    }

   //пока не прописаны стратегии для
    static class SimpleDelivery implements DeliveryStrategy {
        @Override
        public String getName() {
            return "Курьер";
        }

        @Override
        public Price calculateCost(Order order) {
            return new Price(500);
        }

        @Override
        public boolean isAvailable(Order order) {
            return true;
        }

        @Override
        public String getEstimatedTime() {
            return "1 день";
        }
    }

    public static void main(String[] args) {
        //мэнэжжер
        OrderManager manager = new OrderManager(new logging.LoggingProxy());
        //заказ для клиента
        Order order = manager.createOrder("client_1", "Москва");

        //коносльный наблюдатель
        OrderObserver consoleObserver = new ConsoleObserver();
        order.addObserver(consoleObserver);

        Product laptop = new Laptop("Ноутбук ASUS", new Price(50000), new Quantity(5), new Weight(1.5));
        order.addItem(laptop, 1);
        order.setDelivery(new SimpleDelivery());


        order.pay();
        order.pay();

        order.ship();

        order.deliver();

        System.out.println("Общая выручка: " + manager.getTotalRevenue() + " руб.");
        System.out.println("Активных заказов у клиента: " + manager.getActiveOrdersCount("client_1"));
    }
}
