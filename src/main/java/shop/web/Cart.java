package shop.web;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentSkipListMap;

/** Корзина: ID товара → количество. @SessionScope — у каждого посетителя своя. */
@Component
@SessionScope
public class Cart implements Serializable {
    private static final int MAX_QUANTITY = 999;
    private static final int MAX_PRODUCTS = 100;

    private final Map<Integer, Integer> items = new ConcurrentSkipListMap<>();

    public void add(int productId, int quantity) {
        setQuantity(productId, items.getOrDefault(productId, 0) + checked(quantity));
    }

    public void setQuantity(int productId, int quantity) {
        checked(quantity);
        if (!items.containsKey(productId) && items.size() >= MAX_PRODUCTS) {
            throw new IllegalArgumentException("В корзине слишком много разных товаров");
        }
        items.put(productId, quantity);
    }

    public void remove(int productId) {
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    public Map<Integer, Integer> getItems() {
        return new TreeMap<>(items);
    }

    /** Сколько всего штук в корзине. */
    public int getCount() {
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }

    private static int checked(int quantity) {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Количество — от 1 до " + MAX_QUANTITY);
        }
        return quantity;
    }
}
