package shop.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Product {
    /** Больше в столбец NUMERIC(10, 2) не помещается. */
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private Integer id;
    private String name;
    private BigDecimal price;
    private int stock;
    private Category category;

    public Product(Integer id, String name, BigDecimal price, int stock, Category category) {
        this.id = id;
        setName(name);
        setPrice(price);
        setStock(stock);
        setCategory(category);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название товара не может быть пустым");
        }
        if (name.trim().length() > 100) {
            throw new IllegalArgumentException("Название товара длиннее 100 символов");
        }
        this.name = name.trim();
    }

    public BigDecimal getPrice() { return price; }

    public void setPrice(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Цена должна быть больше нуля");
        }
        if (price.compareTo(MAX_PRICE) > 0) {
            throw new IllegalArgumentException("Слишком большая цена");
        }
        if (price.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("В цене не больше двух знаков после запятой");
        }
        this.price = price;
    }

    public int getStock() { return stock; }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Остаток не может быть отрицательным");
        }
        this.stock = stock;
    }

    public Category getCategory() { return category; }

    public void setCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("У товара должна быть категория");
        }
        this.category = category;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Product other = (Product) obj;
        return Objects.equals(id, other.id) && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return String.format("#%d %-28s %10s сом  склад: %3d  [%s]",
                id, name, price.toPlainString(), stock, category.getName());
    }
}
