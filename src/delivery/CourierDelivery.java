package delivery;

import model.attributes.Price;
import order.Order;

public class CourierDelivery implements DeliveryStrategy {
    private static final int MAX_WEIGHT_KG = 20;
    private static final int COST = 500;

    @Override
    public String getName() {
        return "Курьерская доставка";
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
            throw new IllegalStateException("Курьерская доставка недоступна: превышен вес 20 кг");
        }
        return new Price(COST);
    }

    @Override
    public String getEstimatedTime() {
        return "1–2 дня";
    }
}
