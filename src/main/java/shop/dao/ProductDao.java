package shop.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import shop.model.Category;
import shop.model.Product;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductDao {
    private static final String SELECT_WITH_CATEGORY =
            "SELECT p.id, p.name, p.price, p.stock, c.id AS category_id, c.name AS category_name "
          + "FROM products p "
          + "JOIN categories c ON c.id = p.category_id ";

    private final JdbcTemplate jdbc;

    public ProductDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Product create(Product p) {
        String sql = "INSERT INTO products (name, price, stock, category_id) VALUES (?, ?, ?, ?) RETURNING id";
        p.setId(jdbc.queryForObject(sql, Integer.class,
                p.getName(), p.getPrice(), p.getStock(), p.getCategory().getId()));
        return p;
    }

    public Optional<Product> findById(int id) {
        return jdbc.query(SELECT_WITH_CATEGORY + "WHERE p.id = ?", ProductDao::map, id)
                .stream().findFirst();
    }

    public List<Product> findAll() {
        return jdbc.query(SELECT_WITH_CATEGORY + "ORDER BY p.id", ProductDao::map);
    }

    public List<Product> search(String text, Integer categoryId, BigDecimal maxPrice) {
        String sql = SELECT_WITH_CATEGORY
                + "WHERE p.name ILIKE ? "
                + "AND (CAST(? AS INT) IS NULL OR c.id = ?) "
                + "AND (CAST(? AS NUMERIC) IS NULL OR p.price <= ?) "
                + "ORDER BY p.price";
        return jdbc.query(sql, ProductDao::map,
                "%" + text + "%", categoryId, categoryId, maxPrice, maxPrice);
    }

    public boolean update(Product p) {
        return jdbc.update("UPDATE products SET name = ?, price = ?, stock = ?, category_id = ? WHERE id = ?",
                p.getName(), p.getPrice(), p.getStock(), p.getCategory().getId(), p.getId()) == 1;
    }

    /** Списывает товар со склада. false — товара не хватает, остаток не изменён. */
    public boolean takeFromStock(int productId, int quantity) {
        return jdbc.update("UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?",
                quantity, productId, quantity) == 1;
    }

    /** Возвращает на склад все товары заказа. */
    public void returnToStock(int orderId) {
        jdbc.update("UPDATE products p SET stock = p.stock + oi.quantity "
                + "FROM order_items oi WHERE oi.product_id = p.id AND oi.order_id = ?", orderId);
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM products WHERE id = ?", id) == 1;
    }

    private static Product map(ResultSet rs, int rowNum) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getBigDecimal("price"),
                rs.getInt("stock"),
                new Category(rs.getInt("category_id"), rs.getString("category_name")));
    }
}
