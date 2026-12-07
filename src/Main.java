import factory.ProductFactories.LaptopFactory;
import factory.ProductFactories.MilkFactory;
import factory.ProductFactories.SmartphoneFactory;
import factory.ProductFactories.TShirtFactory;
import handlers.CommandSender;
import logging.LoggingProxy;
import model.attributes.Price;
import model.attributes.Quantity;
import model.attributes.Weight;
import model.products.Product;
import order.Order;
import shop.ShopFacade;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        ShopFacade shop = new ShopFacade();

        try (LoggingProxy logger = shop.getLogger()) {
            Product laptop = new LaptopFactory().createProduct("Ноутбук MacBook Pro", new Price(120000), new Quantity(10), new Weight(2.0));
            Product phone = new SmartphoneFactory().createProduct("Смартфон Galaxy S24", new Price(70000), new Quantity(15), new Weight(0.2));
            Product tshirt = new TShirtFactory().createProduct("Футболка Армани", new Price(15000), new Quantity(30), new Weight(0.2));
            Product milk = new MilkFactory().createProduct("Молоко Простоквашино", new Price(90), new Quantity(40), new Weight(0.9));
            shop.addProduct(laptop);
            shop.addProduct(phone);
            shop.addProduct(tshirt);
            shop.addProduct(milk);

            String mode = args.length > 0 ? args[0] : "all";
            switch (mode) {
                case "1":
                    scenario1(shop, laptop, milk);
                    break;
                case "2":
                    scenario2(shop, laptop, milk);
                    break;
                case "3":
                    scenario3(shop, phone);
                    break;
                case "4":
                    scenario4(shop, laptop);
                    break;
                case "console":
                    interactive(shop);
                    break;
                default:
                    scenario1(shop, laptop, milk);
                    scenario2(shop, laptop, milk);
                    scenario3(shop, phone);
                    scenario4(shop, laptop);
                    interactive(shop);
            }
        }
    }

    private static void scenario1(ShopFacade shop, Product laptop, Product milk) throws Exception {
        System.out.println("- Сценарий 1: логирование в консоль в текстовом формате -");
        LoggingProxy logger = shop.getLogger();
        logger.setLoggerFromString("console");
        logger.setFormatterFromString("text");
        List<int[]> items = new ArrayList<>();
        items.add(new int[]{laptop.getId(), 1});
        items.add(new int[]{milk.getId(), 2});
        Order order = shop.createOrder("ivanov", "Москва", items);
        shop.payOrder(order.getId());
        System.out.println();
    }

    private static void scenario2(ShopFacade shop, Product laptop, Product milk) throws Exception {
        System.out.println("- Сценарий 2: логирование в файл logs.json в формате JSON -");
        LoggingProxy logger = shop.getLogger();
        logger.setFileLogger("logs.json");
        logger.setFormatterFromString("json");
        System.out.println("События пишутся в logs.json, в консоль не выводятся");
        shop.changePrice(laptop.getId(), 150000);
        shop.changeQuantity(milk.getId(), 35);
        System.out.println();
    }

    private static void scenario3(ShopFacade shop, Product phone) throws Exception {
        System.out.println("- Сценарий 3: отключение логирования и повторное включение -");
        LoggingProxy logger = shop.getLogger();
        logger.setLoggerFromString("null");
        System.out.println("Логгер отключён: создаю и отменяю заказ, записей в лог нет");
        List<int[]> items = new ArrayList<>();
        items.add(new int[]{phone.getId(), 2});
        Order order = shop.createOrder("petrov", "Сочи", items);
        shop.cancelOrder(order.getId());
        System.out.println("Заказ " + order.getId() + " отменён при выключенном логгере, включаю обратно");
        logger.setLoggerFromString("console");
        shop.changeQuantity(phone.getId(), 15);
        System.out.println();
    }

    private static void scenario4(ShopFacade shop, Product laptop) throws Exception {
        System.out.println("- Сценарий 4: переключение формата на лету (csv -> text) -");
        LoggingProxy logger = shop.getLogger();
        logger.setLoggerFromString("console");
        logger.setFormatterFromString("csv");
        shop.changePrice(laptop.getId(), 130000);
        logger.setFormatterFromString("text");
        shop.changePrice(laptop.getId(), 120000);
        System.out.println();
    }

    private static void interactive(ShopFacade shop) {
        System.out.println("- Интерактивный режим (help) -");
        CommandSender sender = new CommandSender(shop);
        sender.printHelp();
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print(">.< ");
            if (!scanner.hasNextLine()) {
                break;
            }
            if (!sender.execute(scanner.nextLine())) {
                break;
            }
        }
    }
}
