package delivery;

import model.attributes.Price;
import order.Order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeliveryProxy implements DeliveryStrategy {
    private DeliveryStrategy realStrategy;
    private int tariffVersion;
    private final Map<String, Price> cache;
    private final List<String> logs;

    public DeliveryProxy(DeliveryStrategy realStrategy) {
        if (realStrategy == null) {
            throw new IllegalArgumentException("Реальная стратегия доставки не может быть null");
        }
        this.realStrategy = realStrategy;
        this.tariffVersion = 1;
        this.cache = new HashMap<>();
        this.logs = new ArrayList<>();
    }

    public void setStrategy(DeliveryStrategy newStrategy) {
        if (newStrategy == null) {
            throw new IllegalArgumentException("Стратегия доставки не может быть null");
        }
        this.realStrategy = newStrategy;
        this.tariffVersion++;
        this.cache.clear();
        logs.add(String.format("[Смена стратегии] активна '%s', версия тарифа %d, кеш инвалидирован",
                newStrategy.getName(), tariffVersion));
    }

    public int getTariffVersion() { return tariffVersion; }

    @Override
    public String getName() {
        return realStrategy.getName() + " (через Proxy)";
    }

    @Override
    public boolean isAvailable(Order order) {
        return realStrategy.isAvailable(order);
    }

    @Override
    public Price calculateCost(Order order) {
        if (!realStrategy.isAvailable(order)) {
            logs.add(String.format("[Отказ] %s недоступна для заказа #%d",
                    realStrategy.getName(), order != null ? order.getId() : -1));
            throw new IllegalStateException(
                    "Доставка недоступна: " + realStrategy.getName());
        }

        String cacheKey = buildCacheKey(order);
        Price cachedPrice = cache.get(cacheKey);

        if (cachedPrice != null) {
            logs.add(String.format("[Кеш] %s для заказа #%d: %s",
                    realStrategy.getName(), order.getId(), cachedPrice));
            return new Price(cachedPrice.getValue());
        }

        Price calculatedPrice = realStrategy.calculateCost(order);
        cache.put(cacheKey, new Price(calculatedPrice.getValue()));
        logs.add(String.format("[Новый расчёт] %s для заказа #%d: %s",
                realStrategy.getName(), order.getId(), calculatedPrice));
        return new Price(calculatedPrice.getValue());
    }

    private String buildCacheKey(Order order) {
        return realStrategy.getClass().getSimpleName()
                + "|tariff=" + tariffVersion
                + "|order=" + order.getId()
                + "|region=" + order.getRegion()
                + "|weight=" + order.getTotalWeight().getValue()
                + "|ver=" + order.getItemsVersion();
    }

    @Override
    public String getEstimatedTime() {
        return realStrategy.getEstimatedTime();
    }

    public List<String> getLogs() {
        return Collections.unmodifiableList(logs);
    }

    public void clearCache() {
        cache.clear();
        logs.add("[Инвалидация] данные, влияющие на тариф, изменились, кеш очищен");
    }
}