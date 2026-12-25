package shop.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ModelValidationTest {
    private final Category books = new Category(1, "Книги");

    @Test
    void customerRejectsBadEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer("Алина", "не-почта", null, "Бишкек"));
    }

    @Test
    void customerRejectsEmptyName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer("   ", "a@mail.kg", null, "Бишкек"));
    }

    @Test
    void customersWithSameEmailAreEqual() {
        Customer a = new Customer("Алина", "ALINA@mail.kg", null, "Бишкек");
        Customer b = new Customer("Алина А.", "alina@mail.kg", null, "Ош");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void productRejectsZeroPriceAndNegativeStock() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, "Книга", BigDecimal.ZERO, 1, books));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, "Книга", new BigDecimal("100"), -1, books));
    }

    @Test
    void orderTotalIsSumOfItems() {
        Product p1 = new Product(1, "Книга", new BigDecimal("1350.00"), 10, books);
        Product p2 = new Product(2, "Блокнот", new BigDecimal("199.90"), 10, books);
        Order order = new Order(new Customer("Алина", "a@mail.kg", null, "Бишкек"));
        order.addItem(new OrderItem(p1, 2, p1.getPrice()));
        order.addItem(new OrderItem(p2, 1, p2.getPrice()));
        assertEquals(new BigDecimal("2899.90"), order.getTotal());
    }

    @Test
    void sameProductCannotBeAddedTwice() {
        Product p = new Product(1, "Книга", new BigDecimal("100"), 10, books);
        Order order = new Order(new Customer("Алина", "a@mail.kg", null, "Бишкек"));
        order.addItem(new OrderItem(p, 1, p.getPrice()));
        assertThrows(IllegalArgumentException.class, () -> order.addItem(new OrderItem(p, 1, p.getPrice())));
    }

    @Test
    void statusTransitions() {
        assertTrue(OrderStatus.NEW.canMoveTo(OrderStatus.PAID));
        assertTrue(OrderStatus.PAID.canMoveTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.SHIPPED.canMoveTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.NEW.canMoveTo(OrderStatus.SHIPPED));
    }
}
