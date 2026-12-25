package shop.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;
import shop.model.Category;
import shop.model.Order;
import shop.model.OrderItem;
import shop.model.OrderStatus;
import shop.model.Product;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Здесь только SQL. Границы транзакции задаёт OrderService через @Transactional:
 * все запросы внутри одного метода сервиса идут через одно соединение.
 */
@Repository
public class OrderDao {
    private static final String SELECT_FULL =
            "SELECT o.id AS order_id, o.created_at, o.status, "
          + "       cu.id, cu.full_name, cu.email, cu.phone, cu.city, "
          + "       oi.quantity, oi.price AS item_price, "
          + "       p.id AS product_id, p.name AS product_name, p.price AS product_price, p.stock, "
          + "       c.id AS category_id, c.name AS category_name "
          + "FROM orders o "
          + "JOIN customers cu ON cu.id = o.customer_id "
          + "JOIN order_items oi ON oi.order_id = o.id "
          + "JOIN products p ON p.id = oi.product_id "
          + "JOIN categories c ON c.id = p.category_id ";

    private final JdbcTemplate jdbc;

    public OrderDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insertOrder(Order order) {
        order.setId(jdbc.queryForObject(
                "INSERT INTO orders (customer_id, created_at, status) VALUES (?, ?, ?) RETURNING id",
                Integer.class,
                order.getCustomer().getId(),
                Timestamp.valueOf(order.getCreatedAt()),
                order.getStatus().name()));
    }

    public void insertItem(int orderId, OrderItem item) {
        jdbc.update("INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)",
                orderId, item.getProduct().getId(), item.getQuantity(), item.getPrice());
    }

    /** Блокирует строку заказа до конца транзакции: второй такой же запрос подождёт. */
    public void lock(int orderId) {
        jdbc.queryForList("SELECT id FROM orders WHERE id = ? FOR UPDATE", Integer.class, orderId);
    }

    public void updateStatus(int orderId, OrderStatus status) {
        jdbc.update("UPDATE orders SET status = ? WHERE id = ?", status.name(), orderId);
    }

    public Optional<Order> findById(int id) {
        return load(SELECT_FULL + "WHERE o.id = ? ORDER BY p.name", id).stream().findFirst();
    }

    public List<Order> findByCustomer(int customerId) {
        return load(SELECT_FULL + "WHERE cu.id = ? ORDER BY o.created_at DESC, o.id DESC, p.name", customerId);
    }

    public List<Order> findAll() {
        return load(SELECT_FULL + "ORDER BY o.created_at DESC, o.id DESC, p.name");
    }

    private List<Order> load(String sql, Object... args) {
        ResultSetExtractor<List<Order>> extractor = OrderDao::readOrders;
        return jdbc.query(sql, extractor, args);
    }

    /** Одна строка результата — одна позиция. Собираем строки в заказы. */
    private static List<Order> readOrders(ResultSet rs) throws SQLException {
        Map<Integer, Order> orders = new LinkedHashMap<>();
        while (rs.next()) {
            int orderId = rs.getInt("order_id");
            Order order = orders.get(orderId);
            if (order == null) {
                order = new Order(orderId, CustomerDao.map(rs, 0),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        OrderStatus.valueOf(rs.getString("status")));
                orders.put(orderId, order);
            }
            Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getBigDecimal("product_price"),
                    rs.getInt("stock"),
                    new Category(rs.getInt("category_id"), rs.getString("category_name")));
            order.addItem(new OrderItem(product, rs.getInt("quantity"), rs.getBigDecimal("item_price")));
        }
        return new ArrayList<>(orders.values());
    }
}
