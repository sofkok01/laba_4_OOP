package shop;

import delivery.DeliveryProxy;
import logging.LogEvent;
import logging.LogLevel;
import logging.LogSource;
import logging.LoggingProxy;
import model.attributes.Price;
import model.products.Product;
import order.Order;
import order.OrderItem;
import order.OrderManager;
import order.OrderStatus;
import storage.Warehouse;

import java.util.ArrayList;
import java.util.List;

public class OrderMediator {
    private final Warehouse warehouse;
    private final OrderManager orderManager;
    private final List<DeliveryProxy> registeredProxies;
    private final LoggingProxy logger;

    public OrderMediator(Warehouse warehouse, OrderManager orderManager, LoggingProxy logger) {
        if (warehouse == null) {
            throw new IllegalArgumentException("Склад не может быть null");
        }
        if (orderManager == null) {
            throw new IllegalArgumentException("Менеджер заказов не может быть null");
        }
        this.warehouse = warehouse;
        this.orderManager = orderManager;
        this.logger = logger;
        this.registeredProxies = new ArrayList<>();
    }

    private void log(LogLevel level, String source, String message) {
        if (logger != null) {
            logger.log(new LogEvent(level, source, message));
        }
    }

    public void registerDeliveryProxy(DeliveryProxy proxy) {
        if (proxy != null && !registeredProxies.contains(proxy)) {
            registeredProxies.add(proxy);
        }
    }

    public boolean isProductInActiveOrders(Product product) {
        for (Order o : orderManager.getAllOrders()) {
            if (!o.getStatus().isActive()) {
                continue;
            }
            for (OrderItem item : o.getItems()) {
                if (item.getProductId() == product.getId()) {
                    return true;
                }
            }
        }
        return false;
    }

    public Order createOrder(String customerId, String region, List<int[]> requestedItems) {
        if (requestedItems == null || requestedItems.isEmpty()) {
            throw new IllegalArgumentException("Заказ не может быть пустым");
        }
        if (orderManager.getActiveOrdersCount(customerId) >= OrderManager.MAX_ACTIVE_ORDERS_PER_CUSTOMER) {
            throw new IllegalStateException("Клиент " + customerId + " достиг лимита активных заказов");
        }

        for (int[] req : requestedItems) {
            int productId = req[0];
            int quantity = req[1];
            if (quantity <= 0) {
                throw new IllegalArgumentException("Количество должно быть больше 0 (товар ID " + productId + ")");
            }
            Product p = warehouse.findById(productId);
            if (p == null) {
                throw new IllegalArgumentException("Товар не найден на складе: ID " + productId);
            }
            if (warehouse.getAvailable(productId) < quantity) {
                throw new IllegalStateException("Недостаточно товара ID " + productId
                        + ": доступно " + warehouse.getAvailable(productId) + ", запрошено " + quantity);
            }
        }

        Order order = orderManager.createOrder(customerId, region);
        List<int[]> reservedList = new ArrayList<>();
        try {
            for (int[] req : requestedItems) {
                order.addItem(warehouse.findById(req[0]), req[1]);
                warehouse.reserve(req[0], req[1]);
                reservedList.add(req);
                log(LogLevel.INFO, LogSource.WAREHOUSE, "Резерв: " + warehouse.findById(req[0]).getName()
                        + " ID " + req[0] + ", " + req[1] + " шт. (доступно теперь "
                        + warehouse.getAvailable(req[0]) + ")");
            }
        } catch (RuntimeException e) {
            for (int[] done : reservedList) {
                warehouse.releaseReserve(done[0], done[1]);
            }
            orderManager.removeOrder(order);
            log(LogLevel.ERROR, LogSource.ERROR, "Заказ не создан, резервы откатаны: " + e.getMessage());
            throw new IllegalStateException("Заказ не создан, изменения откатаны: " + e.getMessage());
        }
        log(LogLevel.INFO, LogSource.ORDER, "Создан заказ: " + order);
        return order;
    }

    public void payOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Заказ не может быть null");
        }
        order.pay();
    }

    public void shipOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Заказ не может быть null");
        }
        if (order.getStatus() != OrderStatus.PAID) {
            throw new IllegalStateException("Отправить можно только оплаченный заказ (текущий статус: "
                    + order.getStatus().getDescription() + ")");
        }
            List<int[]> committed = new ArrayList<>();
            try {
                for (OrderItem item : order.getItems()) {
                    if (item.isGift()) {
                        continue;
                    }
                    int productId = item.getProductId();
                    int amount = item.getOrderedQuantity().getValue();
                    warehouse.commitReserve(productId, amount);
                    committed.add(new int[]{productId, amount});
                    log(LogLevel.INFO, LogSource.WAREHOUSE, "Списание со склада: товар ID " + productId
                            + ", " + amount + " шт. (заказ #" + order.getId() + ")");
                }
                order.ship();
        } catch (RuntimeException e) {
            List<String> rollbackErrors = new ArrayList<>();
            for (int[] done : committed) {
                try {
                    Product p = warehouse.findById(done[0]);
                    if (p != null) {
                        p.changeQuantity(done[1]);
                    }
                    warehouse.reserve(done[0], done[1]);
                } catch (RuntimeException rollbackError) {
                    rollbackErrors.add("ID " + done[0] + ": " + rollbackError.getMessage());
                }
            }
            String message = "Отправка не выполнена: " + e.getMessage();
            if (!rollbackErrors.isEmpty()) {
                message += "; ошибки отката списания: " + String.join("; ", rollbackErrors);
            }
            throw new IllegalStateException(message, e);
        }
    }

    public void cancelOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Заказ не может быть null");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Заказ уже отменён");
        }
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Нельзя отменить заказ после отправки");
        }
        if (order.getStatus() == OrderStatus.PENDING || order.getStatus() == OrderStatus.PAID) {
            for (OrderItem item : order.getItems()) {
                if (item.isGift()) {
                    continue;
                }
                warehouse.releaseReserve(item.getProductId(), item.getOrderedQuantity().getValue());
                log(LogLevel.INFO, LogSource.WAREHOUSE, "Возврат резерва: товар ID " + item.getProductId()
                        + ", " + item.getOrderedQuantity().getValue() + " шт. (заказ #" + order.getId() + ")");
            }
        }
        order.cancel();
    }

    public void changePrice(Product product, Price newPrice) {
        if (product == null) {
            throw new IllegalArgumentException("Товар не может быть null");
        }
        product.setPrice(newPrice);
        invalidateDeliveryCaches();
    }

    public void changeQuantity(Product product, int delta) {
        if (product == null) {
            throw new IllegalArgumentException("Товар не может быть null");
        }
        if (delta < 0 && product.getQuantity().getValue() + delta < getReserved(product.getId())) {
            throw new IllegalStateException("Слишком большая отрицательная дельта: часть остатка зарезервирована под заказы");
        }
        product.changeQuantity(delta);
        log(LogLevel.INFO, LogSource.WAREHOUSE, "Изменение остатка: " + product.getName() + " ID "
                + product.getId() + ", дельта " + (delta >= 0 ? "+" : "") + delta
                + " (осталось " + product.getQuantity().getValue() + "): " + warehouse);
        invalidateDeliveryCaches();
    }

    public void transferProduct(Product product, Warehouse target) {
        if (product == null) {
            throw new IllegalArgumentException("Товар не может быть null");
        }
        transferProduct(product, target, warehouse.getAvailable(product.getId()));
    }

    public void transferProduct(Product product, Warehouse target, int quantity) {
        if (product == null || target == null) {
            throw new IllegalArgumentException("Товар и склад не могут быть null");
        }
        if (target == warehouse) {
            throw new IllegalArgumentException("Целевой склад совпадает с исходным");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Переносимое количество должно быть больше 0");
        }
        Product source = warehouse.findById(product.getId());
        if (source == null) {
            throw new IllegalArgumentException("Товар не найден на складе: ID " + product.getId());
        }
        if (getReserved(product.getId()) > 0) {
            throw new IllegalStateException("Нельзя переносить товар с активным резервом");
        }
        if (isProductInActiveOrders(source)) {
            throw new IllegalStateException("Нельзя переносить товар, участвующий в активных заказах: ID "
                    + product.getId());
        }
        if (quantity > source.getQuantity().getValue()) {
            throw new IllegalStateException("Недостаточно товара для переноса ID " + product.getId()
                    + ": на складе " + source.getQuantity().getValue() + ", запрошено " + quantity);
        }
        if (target.getCurrentSize() >= target.getMaxSize()) {
            throw new IllegalStateException("Целевой склад полностью заполнен");
        }

        if (quantity == source.getQuantity().getValue()) {
            target.addProduct(source);
            warehouse.removeById(source.getId());
        } else {
            Product moved = source.clone();
            moved.getQuantity().setValue(quantity);
            target.addProduct(moved);
            source.changeQuantity(-quantity);
        }
        invalidateDeliveryCaches();
    }

    public boolean canRemoveProduct(Product product) {
        if (product == null) {
            return false;
        }
        return getReserved(product.getId()) == 0 && !isProductInActiveOrders(product);
    }

    public int getReserved(int productId) {
        return warehouse.getReservedAmount(productId);
    }

    public void invalidateDeliveryCaches() {
        for (DeliveryProxy proxy : registeredProxies) {
            proxy.clearCache();
        }
    }
}
