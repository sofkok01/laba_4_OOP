package order;

import model.attributes.Price;
import model.attributes.Quantity;
import model.attributes.Weight;
import model.products.Product;

public class OrderItem {
    private final int productId;
    private final String productName;
    private final String category;
    private final Price unitPrice;
    private final Weight unitWeight;
    private Quantity orderedQuantity;
    private final boolean gift;

    public OrderItem(Product product, int quantity) {
        this(product, quantity, false);
    }

    public OrderItem(Product product, int quantity, boolean gift) {
        if (product == null) {
            throw new IllegalArgumentException("Товар не может быть null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество в заказе должно быть больше 0");
        }
        this.productId = product.getId();
        this.productName = product.getName();
        this.category = product.getCategory();
        this.unitPrice = gift ? new Price(0) : new Price(product.getPrice().getValue());
        this.unitWeight = new Weight(product.getWeight().getValue());
        this.orderedQuantity = new Quantity(quantity);
        this.gift = gift;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getCategory() { return category; }
    public Price getUnitPrice() { return new Price(unitPrice.getValue()); }
    public Weight getUnitWeight() { return new Weight(unitWeight.getValue()); }
    public Quantity getOrderedQuantity() { return new Quantity(orderedQuantity.getValue()); }
    public boolean isGift() { return gift; }

    public void increaseQuantity(int delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("Увеличение количества должно быть положительным");
        }
        this.orderedQuantity.change(delta);
    }

    public Price getSubtotal() {
        return new Price(unitPrice.getValue() * orderedQuantity.getValue());
    }

    public Weight getTotalWeight() {
        return new Weight(unitWeight.getValue() * orderedQuantity.getValue());
    }

    @Override
    public String toString() {
        String giftMark = gift ? " [ПОДАРОК]" : "";
        return String.format("%s%s x%d | Цена: %s | Итого: %s | Вес: %s",
                productName, giftMark, orderedQuantity.getValue(), unitPrice, getSubtotal(), getTotalWeight());
    }
}
