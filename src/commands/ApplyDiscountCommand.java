package commands;

import shop.ShopFacade;

public class ApplyDiscountCommand implements Command {
    private final ShopFacade shop;
    private final int orderId;
    private final String discountKind;
    private final int discountValue;

    public ApplyDiscountCommand(ShopFacade shop, int orderId, String discountKind, int discountValue) {
        this.shop = shop;
        this.orderId = orderId;
        this.discountKind = discountKind;
        this.discountValue = discountValue;
    }

    @Override
    public void execute() {
        shop.applyDiscount(orderId, discountKind, discountValue);
        System.out.println("Скидка \"" + discountKind + "\" (" + discountValue + ") применена к заказу #" + orderId);
    }
}
