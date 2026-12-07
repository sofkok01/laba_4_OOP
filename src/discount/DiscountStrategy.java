package discount;

import order.Order;

public interface DiscountStrategy {
    String getName();
    void apply(Order order);

    default int getPriority() {
        throw new UnsupportedOperationException("задать приоритетность акции для корректного подсчета");
    }
}
