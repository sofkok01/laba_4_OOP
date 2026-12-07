package order;

import java.time.LocalDateTime;


public class OrderEvent {
    private final int orderId;
    private final String customerId;
    private final OrderStatus oldStatus;
    private final OrderStatus newStatus;
    private final int totalAmount;
    private final LocalDateTime timestamp;

    public OrderEvent(int orderId, String customerId, OrderStatus oldStatus, OrderStatus newStatus, int totalAmount) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.totalAmount = totalAmount;
        this.timestamp = LocalDateTime.now();
    }

    public int getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
    public OrderStatus getOldStatus() { return oldStatus; }
    public OrderStatus getNewStatus() { return newStatus; }
    public int getTotalAmount() { return totalAmount; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("[Событие заказа #%d | Клиент: %s] %s -> %s (Сумма: %d руб.)",
                orderId, customerId, oldStatus.getDescription(), newStatus.getDescription(), totalAmount);
    }
}
