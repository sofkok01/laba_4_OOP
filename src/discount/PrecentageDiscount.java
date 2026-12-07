package discount;

import order.Order;

public class PrecentageDiscount implements DiscountStrategy {
    private final int percent;

    @Override
    public int getPriority() {
        return 1;
    }

    public PrecentageDiscount(int percent) {
        if (percent <= 0 || percent > 100) {
            throw new IllegalArgumentException("Процент скидки должен быть от 1 до 100");
        }
        this.percent = percent;
    }

    @Override
    public String getName() {
        return "Скидка " + percent + "% на товары";
    }

    @Override
    public void apply(Order order) {
        if (order == null) {
            return;
        }
        int itemsSubtotal = order.getItemsSubtotal().getValue();
        int discountAmount = (itemsSubtotal * percent) / 100;
        order.addItemsDiscountAmount(discountAmount);
    }
}
