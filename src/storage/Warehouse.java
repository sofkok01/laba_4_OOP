package storage;

import exceptions.WarehouseOverflowException;
import model.attributes.Price;
import model.products.Product;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class Warehouse implements Iterable<Product>, Cloneable {
    private List<Product> products;
    private final int maxSize;
    private final Map<Integer, Integer> reserved;

    public Warehouse(int maxSize) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("Размер склада должен быть положительным");
        }
        this.maxSize = maxSize;
        this.products = new ArrayList<>();
        this.reserved = new HashMap<>();
    }

    private Warehouse(Warehouse other) {
        this.maxSize = other.maxSize;
        this.products = new ArrayList<>();
        this.reserved = new HashMap<>();
        for (Product p : other.products) {
            this.products.add(p.clone());
        }
        this.reserved.putAll(other.reserved);
    }

    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Товар не может быть null");
        }
        if (products.size() >= maxSize) {
            throw new WarehouseOverflowException("Превышен лимит вместимости склада");
        }
        products.add(product);
    }

    public int getReservedAmount(int productId) {
        Integer r = reserved.get(productId);
        if (r == null) {
            return 0;
        }
        return r;
    }

    public int getAvailable(int productId) {
        Product p = findById(productId);
        if (p == null) {
            return 0;
        }
        return p.getQuantity().getValue() - getReservedAmount(productId);
    }

    public void reserve(int productId, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Резервируемое количество должно быть больше 0");
        }
        Product p = findById(productId);
        if (p == null) {
            throw new IllegalArgumentException("Товар не найден на складе: ID " + productId);
        }
        if (getAvailable(productId) < amount) {
            throw new IllegalStateException("Недостаточно товара ID " + productId
                    + ": доступно " + getAvailable(productId) + ", запрошено " + amount);
        }
        reserved.put(productId, getReservedAmount(productId) + amount);
    }

    public void releaseReserve(int productId, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Освобождаемое количество должно быть больше 0");
        }
        int current = getReservedAmount(productId);
        if (amount > current) {
            throw new IllegalStateException("Нельзя снять резерв ID " + productId
                    + ": в резерве " + current + ", запрошено " + amount);
        }
        if (amount == current) {
            reserved.remove(productId);
        } else {
            reserved.put(productId, current - amount);
        }
    }

    public void commitReserve(int productId, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Списываемое количество должно быть больше 0");
        }
        Product p = findById(productId);
        if (p == null) {
            throw new IllegalStateException("Товар исчез со склада перед списанием: ID " + productId);
        }
        int current = getReservedAmount(productId);
        if (amount > current) {
            throw new IllegalStateException("Нельзя списать ID " + productId
                    + ": в резерве " + current + ", запрошено " + amount);
        }
        p.changeQuantity(-amount);
        if (amount == current) {
            reserved.remove(productId);
        } else {
            reserved.put(productId, current - amount);
        }
    }

    public boolean removeById(int id) {
        if (getReservedAmount(id) > 0) {
            throw new IllegalStateException("Нельзя удалить товар ID " + id + ": есть резерв под активный заказ");
        }
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == id) {
                products.remove(i);
                return true;
            }
        }
        return false;
    }

    public void removeByIndex(int index) {
        if (index < 0 || index >= products.size()) {
            throw new IndexOutOfBoundsException("Некорректный индекс: " + index);
        }
        Product p = products.get(index);
        if (getReservedAmount(p.getId()) > 0) {
            throw new IllegalStateException("Нельзя удалить товар ID " + p.getId() + ": есть резерв под активный заказ");
        }
        products.remove(index);
    }

    public Product findById(int id) {
        for (Product p : products) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public List<Product> findByCategory(String category) {
        List<Product> result = new ArrayList<>();
        if (category == null) {
            return result;
        }
        for (Product p : products) {
            if (p.getCategory().equalsIgnoreCase(category)) {
                result.add(p);
            }
        }
        return result;
    }

    public List<Product> findByPrice(Price price) {
        List<Product> result = new ArrayList<>();
        if (price == null) {
            return result;
        }
        for (Product p : products) {
            if (p.getPrice().getValue() == price.getValue()) {
                result.add(p);
            }
        }
        return result;
    }

    public void clear() {
        products.clear();
    }

    public int getMaxSize() {
        return maxSize;
    }

    public int getCurrentSize() {
        return products.size();
    }

    public void transferFrom(Warehouse other) {
        if (other == null) {
            throw new IllegalArgumentException("Исходный склад не может быть null");
        }
        if (other == this) {
            throw new IllegalArgumentException("Нельзя перенести товары со склада на этот же склад");
        }

        Iterator<Product> it = other.products.iterator();
        while (it.hasNext() && this.products.size() < this.maxSize) {
            Product p = it.next();
            if (other.getReservedAmount(p.getId()) > 0) {
                continue;
            }
            this.addProduct(p);
            it.remove();
        }
    }

    @Override
    public Warehouse clone() {
        return new Warehouse(this);
    }

    @Override
    public String toString() {
        return String.format("Склад [Вместимость: %d | Товаров: %d | Заполнен: %d%%]",
                maxSize, products.size(), products.size() * 100 / maxSize);
    }

    @Override
    public Iterator<Product> iterator() {
        return new WarehouseIterator();
    }

    private class WarehouseIterator implements Iterator<Product> {
        private int cursor = 0;

        @Override
        public boolean hasNext() {
            return cursor < products.size();
        }

        @Override
        public Product next() {
            if (!hasNext()) {
                throw new NoSuchElementException("Больше нет товаров на складе");
            }
            return products.get(cursor++);
        }
    }
}
