package order;

import delivery.DeliveryStrategy;
import discount.DiscountStrategy;
import model.attributes.Price;
import model.attributes.Weight;
import model.products.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Iterator;

public class Order {
    private static int nextOrderId = 1;

    private final int id;
    private final String customerId;
    private final String region;
    private final List<OrderItem> items;
    private final List<DiscountStrategy> appliedDiscounts;
    private final List<OrderObserver> observers;

    private OrderStatus status;
    private int paidAmount;
    private DeliveryStrategy deliveryStrategy;

    private int itemsDiscountAmount;
    private boolean freeDeliveryApplied;
    private int cashbackEarned;
     private int itemsVersion;

    public Order(String customerId, String region) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("ID клиента не может быть пустым");
        }
        if (region == null || region.isBlank()) {
            throw new IllegalArgumentException("Регион доставки не может быть пустым");
        }
        this.id = nextOrderId++;
        this.customerId = customerId;
        this.region = region;
        this.items = new ArrayList<>();
        this.appliedDiscounts = new ArrayList<>();
        this.observers = new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.itemsVersion = 0;
    }

    public void addObserver(OrderObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(OrderStatus oldStatus, OrderStatus newStatus) {
        if (oldStatus == newStatus) {
            return;
        }
        OrderEvent event = new OrderEvent(id, customerId, oldStatus, newStatus, getFinalTotal().getValue());
        for (OrderObserver observer : observers) {
            observer.onOrderChanged(event);
        }
    }

    public void addItem(Product product, int quantity) {
        ensureModifiable();
        if (product == null) {
            throw new IllegalArgumentException("Товар не может быть null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше 0");
        }

        for (OrderItem item : items) {
            if (item.getProductId() == product.getId() && !item.isGift()) {
                item.increaseQuantity(quantity);
                itemsVersion++;
                recalculateDiscounts();
                return;
            }
        }
        items.add(new OrderItem(product, quantity, false));
        itemsVersion++;
        recalculateDiscounts();
    }

    public void addGiftItem(Product giftProduct) {
        if (giftProduct == null) {
            return;
        }
        for (OrderItem item : items) {
            if (item.isGift() && item.getProductId() == giftProduct.getId()) {
                return;
            }
        }
        items.add(new OrderItem(giftProduct, 1, true));
        itemsVersion++;
    }
    public void removeGiftItem(int productId) {
        Iterator<OrderItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            OrderItem item = iterator.next();
            if (item.isGift() && item.getProductId() == productId) {
                iterator.remove();
                itemsVersion++;
                return;
            }
        }
    }

    public void removeItem(Product product) {
        ensureModifiable();
        if (product == null) {
            throw new IllegalArgumentException("Товар не может быть null");
        }
        Iterator<OrderItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            OrderItem item = iterator.next();
            if (!item.isGift() && item.getProductId() == product.getId()) {
                iterator.remove();
                itemsVersion++;
                recalculateDiscounts();
                return;
            }
        }
        throw new IllegalArgumentException("Позиция не найдена в заказе: " + product.getName());
    }

    public void applyDiscount(DiscountStrategy discount) {
        ensureModifiable();
        if (discount == null) {
            throw new IllegalArgumentException("Стратегия скидки не может быть null");
        }
        for (DiscountStrategy existing : appliedDiscounts) {
            if (existing.getClass().equals(discount.getClass())) {
                return;
            }
        }
        appliedDiscounts.add(discount);
        recalculateDiscounts();
    }

    public void recalculateDiscounts() {
        if (status != OrderStatus.PENDING) {
            return;
        }
        this.itemsDiscountAmount = 0;
        this.freeDeliveryApplied = false;
        this.cashbackEarned = 0;
        List<DiscountStrategy> ordered = new ArrayList<>(appliedDiscounts);
        ordered.sort(Comparator.comparingInt(DiscountStrategy::getPriority));
        for (DiscountStrategy strategy : ordered) {
            strategy.apply(this);
        }
    }

    public void setDelivery(DeliveryStrategy deliveryStrategy) {
        ensureModifiable();
        if (deliveryStrategy == null) {
            throw new IllegalArgumentException("Способ доставки не может быть null");
        }
        if (!deliveryStrategy.isAvailable(this)) {
            throw new IllegalStateException("Выбранный способ доставки недоступен для данного заказа: " + deliveryStrategy.getName());
        }
        this.deliveryStrategy = deliveryStrategy;
    }

    private void ensureModifiable() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Нельзя изменять заказ в статусе: " + status.getDescription());
        }
    }

    public void pay() {
        if (status == OrderStatus.PAID) {
            return;
        }
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Оплатить можно только новый заказ (текущий статус: " + status.getDescription() + ")");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Нельзя оплатить пустой заказ");
        }
        if (deliveryStrategy == null) {
            throw new IllegalStateException("Не выбран способ доставки");
        }
        if (!deliveryStrategy.isAvailable(this)) {
            throw new IllegalStateException("Способ доставки стал недоступен перед оплатой");
        }
        OrderStatus old = this.status;
        this.status = OrderStatus.PAID;
        this.paidAmount = getFinalTotal().getValue();
        notifyObservers(old, this.status);
    }

    public void ship() {
        if (status == OrderStatus.SHIPPED) {
            return;
        }
        if (status != OrderStatus.PAID) {
            throw new IllegalStateException("Отправить можно только оплаченный заказ");
        }
        OrderStatus old = this.status;
        this.status = OrderStatus.SHIPPED;
        notifyObservers(old, this.status);
    }

    public void deliver() {
        if (status == OrderStatus.DELIVERED) {
            return;
        }
        if (status != OrderStatus.SHIPPED) {
            throw new IllegalStateException("Доставить можно только отправленный заказ");
        }
        OrderStatus old = this.status;
        this.status = OrderStatus.DELIVERED;
        notifyObservers(old, this.status);
    }

    public void cancel() {
        if (status == OrderStatus.CANCELLED) {
            return;
        }
        if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Нельзя отменить заказ после отправки");
        }
        OrderStatus old = this.status;
        this.status = OrderStatus.CANCELLED;
        notifyObservers(old, this.status);
    }

    public Price getItemsSubtotal() {
        int sum = 0;
        for (OrderItem item : items) {
            sum += item.getSubtotal().getValue();
        }
        return new Price(sum);
    }

    public Weight getTotalWeight() {
        double weight = 0;
        for (OrderItem item : items) {
            weight += item.getTotalWeight().getValue();
        }
        return new Weight(weight);
    }

    public Price getDeliveryCost() {
        if (deliveryStrategy == null || freeDeliveryApplied) {
            return new Price(0);
        }
        return deliveryStrategy.calculateCost(this);
    }

    public Price getFinalTotal() {
        int itemsAfterDiscount = Math.max(0, getItemsSubtotal().getValue() - itemsDiscountAmount);
        int delivery = getDeliveryCost().getValue();
        return new Price(itemsAfterDiscount + delivery);
    }

    public int getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getRegion() { return region; }
    public OrderStatus getStatus() { return status; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public List<DiscountStrategy> getAppliedDiscounts() { return Collections.unmodifiableList(appliedDiscounts); }
    public DeliveryStrategy getDeliveryStrategy() { return deliveryStrategy; }
    public int getItemsVersion() { return itemsVersion; }
    public int getPaidAmount() { return paidAmount; }

    public int getItemsDiscountAmount() { return itemsDiscountAmount; }
    public void addItemsDiscountAmount(int amount) {
        if (amount > 0) {
            this.itemsDiscountAmount += amount;
        }
    }

    public boolean isFreeDeliveryApplied() { return freeDeliveryApplied; }
    public void setFreeDeliveryApplied(boolean freeDeliveryApplied) {
        this.freeDeliveryApplied = freeDeliveryApplied;
    }

    public int getCashbackEarned() { return cashbackEarned; }
    public void addCashbackEarned(int amount) {
        if (amount > 0) {
            this.cashbackEarned += amount;
        }
    }

    @Override
    public String toString() {
        return String.format("Заказ #%d [Клиент: %s | Регион: %s | Статус: %s | Позиций: %d | Вес: %s | Итого: %s | Кешбэк: %d руб.]",
                id, customerId, region, status.getDescription(), items.size(), getTotalWeight(), getFinalTotal(), cashbackEarned);
    }
}
