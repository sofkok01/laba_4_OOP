package order;

public interface OrderObserver {
    void onOrderChanged(OrderEvent event);
}
