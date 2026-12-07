package shop;

import delivery.CourierDelivery;
import delivery.DeliveryProxy;
import delivery.DeliveryStrategy;
import delivery.PickupDelivery;
import delivery.PostDelivery;
import discount.CashbackDiscount;
import discount.DiscountStrategy;
import discount.FreeDeliveryDiscount;
import discount.GiftDiscount;
import discount.PrecentageDiscount;
import model.attributes.Price;
import model.attributes.Quantity;
import model.attributes.Weight;
import model.products.Product;
import order.Order;
import order.OrderItem;
import order.OrderManager;
import order.OrderStatus;
import logging.LoggingProxy;
import storage.Warehouse;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class ShopFacade {
    private final Warehouse warehouse;
    private final OrderManager orderManager;
    private final OrderMediator mediator;
    private final DeliveryProxy defaultDelivery;
    private final Map<String, DeliveryProxy> deliveries;
    private final LoggingProxy logger;

    public ShopFacade() {
        this.logger = new LoggingProxy();
        this.warehouse = new Warehouse(20);
        this.orderManager = new OrderManager(logger);
        this.mediator = new OrderMediator(warehouse, orderManager, logger);
        this.defaultDelivery = new DeliveryProxy(new CourierDelivery());
        mediator.registerDeliveryProxy(defaultDelivery);
        this.deliveries = new LinkedHashMap<>();
        this.deliveries.put("courier", this.defaultDelivery);
        this.deliveries.put("post", new DeliveryProxy(new PostDelivery()));
        this.deliveries.put("pickup", new DeliveryProxy(new PickupDelivery()));
        for (DeliveryProxy proxy : this.deliveries.values()) {
            if (proxy != this.defaultDelivery) {
                mediator.registerDeliveryProxy(proxy);
            }
        }
    }


    public void addProduct(Product product) {
        warehouse.addProduct(product);
        logger.log(new logging.LogEvent(logging.LogLevel.INFO, logging.LogSource.WAREHOUSE,
                "Товар добавлен на склад: " + product));
    }

    public Product getProduct(int productId) {
        return warehouse.findById(productId);
    }

    public Product getProductOrThrow(int productId) {
        Product p = warehouse.findById(productId);
        if (p == null) {
            throw new IllegalArgumentException("Товар не найден на складе: ID " + productId);
        }
        return p;
    }

    public List<Product> getCatalog() {
        List<Product> all = new ArrayList<>();
        for (Product p : warehouse) {
            all.add(p);
        }
        return all;
    }

    public void printCatalog() {
        for (Product p : warehouse) {
            System.out.println("  " + p);
        }
    }

    public int getAvailableAmount(int productId) {
        return warehouse.getAvailable(productId);
    }

    public int getReservedAmount(int productId) {
        return warehouse.getReservedAmount(productId);
    }

    public boolean canRemoveProduct(Product product) {
        return mediator.canRemoveProduct(product);
    }

    public void removeProduct(int productId) {
        warehouse.removeById(productId);
        logger.log(new logging.LogEvent(logging.LogLevel.INFO, logging.LogSource.WAREHOUSE,
                "Товар снят с продажи: ID " + productId));
    }

    public void changePrice(int productId, int newPrice) {
        Product p = warehouse.findById(productId);
        if (p == null) {
            throw new IllegalArgumentException("Товар не найден на складе: ID " + productId);
        }
        int oldPrice = p.getPrice().getValue();
        mediator.changePrice(p, new Price(newPrice));
        logger.log(new logging.LogEvent(logging.LogLevel.INFO, logging.LogSource.PRICE,
                "Смена цены: " + p.getName() + " ID " + p.getId() + ": " + oldPrice + " -> " + newPrice + " руб."));
    }

    public void changeQuantity(int productId, int delta) {
        Product p = warehouse.findById(productId);
        if (p == null) {
            throw new IllegalArgumentException("Товар не найден на складе: ID " + productId);
        }
        mediator.changeQuantity(p, delta);
    }

    // з

    public Order createOrder(String customerId, String region, List<int[]> items) {
        return mediator.createOrder(customerId, region, items);
    }

    public Order createOrder(String customerId, String region, List<int[]> items, DeliveryStrategy delivery) {
        Order order = mediator.createOrder(customerId, region, items);
        if (delivery != null) {
            order.setDelivery(delivery);
        }
        return order;
    }

    public void setOrderDelivery(int orderId, String deliveryKey) {
        Order order = getOrderOrThrow(orderId);
        order.setDelivery(resolveDelivery(deliveryKey));
    }

    public DeliveryStrategy resolveDelivery(String deliveryKey) {
        DeliveryProxy proxy = deliveries.get(deliveryKey == null ? "" : deliveryKey.toLowerCase());
        if (proxy == null) {
            throw new IllegalArgumentException("Неизвестный способ доставки: " + deliveryKey
                    + " (доступно: courier, post, pickup)");
        }
        return proxy;
    }

    public List<String> getDeliveryKeys() {
        return new ArrayList<>(deliveries.keySet());
    }

    public void payOrder(int orderId) {
        payOrder(orderId, null);
    }

    public void payOrder(int orderId, DeliveryStrategy delivery) {
        Order order = getOrderOrThrow(orderId);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Оплатить можно только новый заказ (текущий статус: "
                    + order.getStatus().getDescription() + ")");
        }
        if (order.getDeliveryStrategy() == null) {
            order.setDelivery(delivery != null ? delivery : defaultDelivery);
        }
        mediator.payOrder(order);
    }

    public void shipOrder(int orderId) {
        mediator.shipOrder(getOrderOrThrow(orderId));
    }

    public void cancelOrder(int orderId) {
        mediator.cancelOrder(getOrderOrThrow(orderId));
    }

    public void deliverOrder(int orderId) {
        Order order = getOrderOrThrow(orderId);
        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new IllegalStateException("Доставить можно только отправленный заказ");
        }
        order.deliver();
    }

    public Order getOrder(int orderId) {
        return orderManager.getOrderById(orderId);
    }

    public List<Order> getAllOrders() {
        return orderManager.getAllOrders();
    }

    public List<Order> getCustomerOrders(String customerId) {
        return orderManager.getOrdersByCustomer(customerId);
    }

    public void applyDiscount(int orderId, DiscountStrategy discount) {
        Order order = getOrderOrThrow(orderId);
        order.applyDiscount(discount);
    }

    public void applyDiscount(int orderId, String discountKind, int discountValue) {
        DiscountStrategy discount;
        if ("percent".equalsIgnoreCase(discountKind)) {
            discount = new PrecentageDiscount(discountValue);
        } else if ("freedelivery".equalsIgnoreCase(discountKind)) {
            discount = new FreeDeliveryDiscount(discountValue);
        } else if ("cashback".equalsIgnoreCase(discountKind)) {
            discount = new CashbackDiscount(discountValue);
        } else if ("gift".equalsIgnoreCase(discountKind)) {
            Product gift = warehouse.findById(discountValue);
            if (gift == null) {
                throw new IllegalArgumentException("Подарочный товар не найден: ID " + discountValue);
            }
            discount = new GiftDiscount(gift, 0);
        } else {
            throw new IllegalArgumentException("Неизвестный тип скидки: " + discountKind
                    + " (доступно: percent, gift, freedelivery, cashback)");
        }
        applyDiscount(orderId, discount);
    }

    public List<Product> findByCategory(String category) {
        List<Product> result = new ArrayList<>();
        for (Product p : warehouse) {
            if (p.getCategory().equalsIgnoreCase(category)) {
                result.add(p);
            }
        }
        return result;
    }

    public void printOrderDetails(int orderId) {
        Order order = getOrderOrThrow(orderId);
        System.out.println(order);
        for (OrderItem item : order.getItems()) {
            System.out.println("  " + item);
        }
        if (!order.getAppliedDiscounts().isEmpty()) {
            System.out.println("  Скидки:");
            for (discount.DiscountStrategy d : order.getAppliedDiscounts()) {
                System.out.println("    - " + d.getName());
            }
        }
    }

    // д

    public String getDefaultDeliveryName() {
        return defaultDelivery.getName();
    }

    public void printDeliveryLog() {
        for (String line : defaultDelivery.getLogs()) {
            System.out.println("  " + line);
        }
    }

    public int getTotalRevenue() {
        return orderManager.getTotalRevenue();
    }

    public int getCustomerBonusBalance(String customerId) {
        return orderManager.getCustomerBonusBalance(customerId);
    }

    public LoggingProxy getLogger() {
        return logger;
    }

    private Order getOrderOrThrow(int orderId) {
        Order order = orderManager.getOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден: #" + orderId);
        }
        return order;
    }
}
