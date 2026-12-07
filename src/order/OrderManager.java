package order;

import logging.LogEvent;
import logging.LogLevel;
import logging.LogSource;
import logging.LoggingProxy;

import java.util.*;

public class OrderManager implements OrderObserver {
    public static final int MAX_ACTIVE_ORDERS_PER_CUSTOMER = 5;

    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private final Set<Integer> accountedPaidOrderIds = new HashSet<>();
    private final Set<Integer> refundedOrderIds = new HashSet<>();
    private final Map<String, Integer> customerBonusAccounts = new HashMap<>();
    private final List<OrderEvent> eventHistory = new ArrayList<>();
    private final LoggingProxy logger;
    private int totalRevenue = 0;

    public OrderManager(LoggingProxy logger) {
        this.logger = logger;
    }

    public Order createOrder(String customerId, String region) {
        if (getActiveOrdersCount(customerId) >= MAX_ACTIVE_ORDERS_PER_CUSTOMER) {
            throw new IllegalStateException(
                    String.format("Клиент %s достиг лимита активных заказов (%d)", customerId, MAX_ACTIVE_ORDERS_PER_CUSTOMER));
        }
        Order order = new Order(customerId, region);
        order.addObserver(this);
        orders.put(order.getId(), order);
        return order;
    }

    public int getActiveOrdersCount(String customerId) {
        int count = 0;
        for (Order order : orders.values()) {
            if (order.getCustomerId().equals(customerId) && order.getStatus().isActive()) {
                count++;
            }
        }
        return count;
    }

    public Order getOrderById(int orderId) {
        return orders.get(orderId);
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    public void removeOrder(Order order) {
        orders.remove(order.getId());
    }

    public List<Order> getOrdersByCustomer(String customerId) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders.values()) {
            if (order.getCustomerId().equals(customerId)) {
                result.add(order);
            }
        }
        return result;
    }

    @Override
    public void onOrderChanged(OrderEvent event) {
        eventHistory.add(event);
        if (logger != null) {
            logger.log(new LogEvent(toLogLevel(event.getNewStatus()), LogSource.ORDER,
                    "Заказ #" + event.getOrderId() + ": " + event.getOldStatus() + " -> " + event.getNewStatus()
                            + " (клиент: " + event.getCustomerId() + ", сумма: " + event.getTotalAmount() + " руб.)"));
        }

        if (event.getNewStatus() == OrderStatus.PAID && !accountedPaidOrderIds.contains(event.getOrderId())) {
            accountedPaidOrderIds.add(event.getOrderId());
            totalRevenue += event.getTotalAmount();

            Order order = orders.get(event.getOrderId());
            if (order != null && order.getCashbackEarned() > 0) {
                customerBonusAccounts.merge(event.getCustomerId(), order.getCashbackEarned(), Integer::sum);
            }
        }

        if (event.getNewStatus() == OrderStatus.CANCELLED
                && !refundedOrderIds.contains(event.getOrderId())) {
            Order order = orders.get(event.getOrderId());
            //вычитаем только если заказ действительно был оплачен, отмена НЕоплаченного заказа статистику не меняет
            if (order != null && accountedPaidOrderIds.remove(event.getOrderId())) {
                refundedOrderIds.add(event.getOrderId());
                totalRevenue -= order.getPaidAmount();

                int cashback = order.getCashbackEarned();
                if (cashback > 0) {
                    //бонусы за возвращённый заказ сгорают
                    customerBonusAccounts.merge(event.getCustomerId(), -cashback, Integer::sum);
                }
            }
        }
    }

    private LogLevel toLogLevel(OrderStatus status) {
        if (status == OrderStatus.CANCELLED) {
            return LogLevel.WARNING;
        }
        return LogLevel.INFO;
    }

    public int getTotalRevenue() {
        return totalRevenue;
    }

    public int getCustomerBonusBalance(String customerId) {
        return customerBonusAccounts.getOrDefault(customerId, 0);
    }

    public List<OrderEvent> getEventHistory() {
        return Collections.unmodifiableList(eventHistory);
    }
}
