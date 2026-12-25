package shop.model;

import java.math.BigDecimal;
import java.util.Objects;

public class OrderItem {
    private final Product product;
    private final int quantity;
    private final BigDecimal price;

    public OrderItem(Product product, int quantity, BigDecimal price) {
        if (product == null) {
            throw new IllegalArgumentException("Не указан товар");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше нуля");
        }
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Цена должна быть больше нуля");
        }
        this.product = product;
        this.quantity = quantity;
        this.price = price;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }

    public BigDecimal getSubtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        OrderItem other = (OrderItem) obj;
        return quantity == other.quantity
                && Objects.equals(product, other.product)
                && Objects.equals(price, other.price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(product, quantity, price);
    }

    @Override
    public String toString() {
        return String.format("   %-28s %3d × %s = %s сом",
                product.getName(), quantity, price.toPlainString(), getSubtotal().toPlainString());
    }
}
