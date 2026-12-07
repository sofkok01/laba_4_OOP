package delivery;

import model.attributes.Price;
import order.Order;

public interface DeliveryStrategy {
    String getName();
    Price calculateCost(Order order);
    boolean isAvailable(Order order);
    String getEstimatedTime();
}
