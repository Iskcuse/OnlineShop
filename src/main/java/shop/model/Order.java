package shop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Order {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private Integer id;
    private final Customer customer;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private final List<OrderItem> items = new ArrayList<>();

    public Order(Integer id, Customer customer, LocalDateTime createdAt, OrderStatus status) {
        if (customer == null) {
            throw new IllegalArgumentException("У заказа должен быть покупатель");
        }
        this.id = id;
        this.customer = customer;
        this.createdAt = createdAt;
        this.status = status == null ? OrderStatus.NEW : status;
    }

    public Order(Customer customer) {
        this(null, customer, LocalDateTime.now(), OrderStatus.NEW);
    }

    public void addItem(OrderItem item) {
        for (OrderItem existing : items) {
            if (existing.getProduct().getId().equals(item.getProduct().getId())) {
                throw new IllegalArgumentException("Товар уже есть в заказе: " + item.getProduct().getName());
            }
        }
        items.add(item);
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public OrderStatus getStatus() { return status; }

    public void setStatus(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Нельзя перевести заказ из " + status + " в " + next);
        }
        this.status = next;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Order other = (Order) obj;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Заказ #%d от %s, %s, статус %s%n",
                id, createdAt == null ? "-" : createdAt.format(FMT), customer.getFullName(), status));
        for (OrderItem item : items) {
            sb.append(item).append(System.lineSeparator());
        }
        sb.append("   Итого: ").append(getTotal().toPlainString()).append(" сом");
        return sb.toString();
    }
}
