package discount;

import model.products.Product;
import order.Order;

public class GiftDiscount implements DiscountStrategy {
    private final Product giftProduct;
    private final int minOrderAmount;

    @Override
    public int getPriority() {
        return 2;
    }

    public GiftDiscount(Product giftProduct, int minOrderAmount) {
        if (giftProduct == null) {
            throw new IllegalArgumentException("Подарочный товар не может быть null");
        }
        if (minOrderAmount < 0) {
            throw new IllegalArgumentException("Минимальная сумма заказа не может быть отрицательной");
        }
        this.giftProduct = giftProduct;
        this.minOrderAmount = minOrderAmount;
    }

    @Override
    public String getName() {
        return String.format("Подарок «%s» при заказе от %d руб.", giftProduct.getName(), minOrderAmount);
    }

    @Override
    public void apply(Order order) {
        if (order == null) {
            return;
        }
        if (order.getItemsSubtotal().getValue() >= minOrderAmount) {
            order.addGiftItem(giftProduct);
        } else {
            order.removeGiftItem(giftProduct.getId());
        }
    }
}
