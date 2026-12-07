package commands;

import shop.ShopFacade;

public class ChangeQuantityCommand implements Command {
    private final ShopFacade shop;
    private final int productId;
    private final int delta;

    public ChangeQuantityCommand(ShopFacade shop, int productId, int delta) {
        this.shop = shop;
        this.productId = productId;
        this.delta = delta;
    }

    @Override
    public void execute() {
        int before = shop.getAvailableAmount(productId) + shop.getReservedAmount(productId);
        shop.changeQuantity(productId, delta);
        System.out.println("Остаток товара ID " + productId + ": было " + before
                + ", стало " + (before + delta)
                + " (доступно " + shop.getAvailableAmount(productId) + ", резерв не тронут)");
    }
}
