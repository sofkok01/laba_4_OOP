package discount;

import order.Order;

public class FreeDeliveryDiscount implements DiscountStrategy {
    private final int minOrderAmount;

    @Override
    public int getPriority() {
        return 3;
    }

    public FreeDeliveryDiscount(int minOrderAmount) {
        if (minOrderAmount < 0) {
            throw new IllegalArgumentException("Минимальная сумма заказа не может быть отрицательной");
        }
        this.minOrderAmount = minOrderAmount;
    }

    @Override
    public String getName() {
        return minOrderAmount == 0 ? "Бесплатная доставка" : "Бесплатная доставка при заказе от " + minOrderAmount + " руб.";
    }

    @Override
    public void apply(Order order) {
        if (order == null) {
            return;
        }
        if (order.getItemsSubtotal().getValue() >= minOrderAmount) {
            order.setFreeDeliveryApplied(true);
        }
    }
}

