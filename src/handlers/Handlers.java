package handlers;

import shop.ShopFacade;

public class Handlers {

    public static CommandHandler buildChain(ShopFacade shop) {
        LoggingHandler logging = new LoggingHandler();
        CatalogHandler catalog = new CatalogHandler();
        OrderHandler order = new OrderHandler();
        QueryHandler query = new QueryHandler();
        HelpHandler help = new HelpHandler();
        logging.linkWith(catalog);
        catalog.linkWith(order);
        order.linkWith(query);
        query.linkWith(help);
        return logging;
    }

    public static void printHelp() {
        System.out.println("Поддерживаемые команды:");
        System.out.println(" catalog — каталог склада (остаток/резерв)");
        System.out.println(" product <id> — карточка товара");
        System.out.println(" find <категория> — поиск по категории (electronics, clothing, food)");
        System.out.println(" price <id> <цена> — сменить цену товара");
        System.out.println(" qty <id> <+/-дельта> — изменить остаток товара");
        System.out.println(" remove <id> — снять товар с продажи");
        System.out.println(" order <клиент> <регион> <id>:<кол-во>[,...] [delivery=courier|post|pickup] [discount=<percent|gift|freedelivery|cashback>:<значение>] — создать заказ с выбором доставки и акции");
        System.out.println(" pay <id заказа> — оплатить");
        System.out.println(" ship <id заказа> — отправить");
        System.out.println(" cancel <id заказа> — отменить");
        System.out.println(" deliver <id заказа> — отметить доставку");
        System.out.println(" orderinfo <id заказа> — состав и скидки заказа");
        System.out.println(" discount <id заказа> <percent|gift|freedelivery|cashback> <значение> — скидка");
        System.out.println(" orders — все заказы");
        System.out.println(" stats [клиент] — выручка и бонусы");
        System.out.println(" deliverylog — журнал расчётов доставки");
        System.out.println(" set_logger <console|null|file <имя_файла>> — выбрать получатель логов");
        System.out.println(" set_format <text|json|csv> — выбрать формат логов");
        System.out.println(" exit — выход");
    }

    public static int parsePositiveInt(String s, String what) {
        try {
            int v = Integer.parseInt(s);
            if (v <= 0) {
                throw new IllegalArgumentException(what + " должно быть положительным числом: \"" + s + "\"");
            }
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " должно быть целым числом: \"" + s + "\"");
        }
    }

    public static int parseInt(String s, String what) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " должно быть целым числом: \"" + s + "\"");
        }
    }
}
