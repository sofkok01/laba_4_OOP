package delivery;

import model.attributes.Price;
import order.Order;

public class PickupDelivery implements DeliveryStrategy {
    @Override
    public String getName() {
        return "Самовывоз из пункта выдачи";
    }

    @Override
    public boolean isAvailable(Order order) {
        return order != null;
    }

    @Override
    public Price calculateCost(Order order) {
        if (!isAvailable(order)) {
            throw new IllegalStateException("Самовывоз недоступен для пустого заказа");
        }
        return new Price(0);
    }

    @Override
    public String getEstimatedTime() {
        return "1–3 дня";
    }
}
