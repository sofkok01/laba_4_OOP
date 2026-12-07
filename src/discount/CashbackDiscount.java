package discount;

import order.Order;

public class CashbackDiscount implements DiscountStrategy {
    private final int cashbackPercent;

    @Override
    public int getPriority() {
        return 4;
    }

    public CashbackDiscount(int cashbackPercent) {
        if (cashbackPercent <= 0 || cashbackPercent > 100) {
            throw new IllegalArgumentException("Процент кешбэка должен быть от 1 до 100");
        }
        this.cashbackPercent = cashbackPercent;
    }

    @Override
    public String getName() {
        return "Кешбэк " + cashbackPercent + "% бонусами";
    }

    @Override
    public void apply(Order order) {
        if (order == null) {
            return;
        }
        int itemsSubtotal = Math.max(0,
                order.getItemsSubtotal().getValue() - order.getItemsDiscountAmount());
        int cashback = (itemsSubtotal * cashbackPercent) / 100;
        order.addCashbackEarned(cashback);
    }
}
