package delivery;

import model.attributes.Price;
import order.Order;

public class PostDelivery implements DeliveryStrategy {
    private static final int MAX_WEIGHT_KG = 10;
    private static final int COST = 200;

    @Override
    public String getName() {
        return "Почта России";
    }

    @Override
    public boolean isAvailable(Order order) {
        if (order == null) {
            return false;
        }
        return order.getTotalWeight().getValue() <= MAX_WEIGHT_KG;
    }

    @Override
    public Price calculateCost(Order order) {
        if (!isAvailable(order)) {
            throw new IllegalStateException("Доставка почтой недоступна: превышен вес 10 кг");
        }
        return new Price(COST);
    }

    @Override
    public String getEstimatedTime() {
        return "5–10 дней";
    }
}
