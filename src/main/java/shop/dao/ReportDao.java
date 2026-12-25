package shop.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import shop.model.report.CategoryRevenue;
import shop.model.report.CustomerStats;
import shop.model.report.StatusStats;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class ReportDao {
    private final JdbcTemplate jdbc;

    public ReportDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<CategoryRevenue> revenueByCategory() {
        String sql = "SELECT c.name, "
                + "       COALESCE(SUM(oi.quantity), 0) AS units, "
                + "       COALESCE(SUM(oi.quantity * oi.price), 0) AS revenue "
                + "FROM categories c "
                + "LEFT JOIN products p ON p.category_id = c.id "
                + "LEFT JOIN order_items oi ON oi.product_id = p.id "
                + "     AND oi.order_id IN (SELECT id FROM orders WHERE status <> 'CANCELLED') "
                + "GROUP BY c.name "
                + "ORDER BY revenue DESC, c.name";
        return jdbc.query(sql, (rs, n) -> new CategoryRevenue(
                rs.getString("name"), rs.getInt("units"), rs.getBigDecimal("revenue")));
    }

    public List<CustomerStats> topCustomers(BigDecimal minTotal) {
        String sql = "SELECT cu.full_name, cu.city, "
                + "       COUNT(DISTINCT o.id) AS orders_count, "
                + "       SUM(oi.quantity * oi.price) AS total_spent "
                + "FROM customers cu "
                + "JOIN orders o ON o.customer_id = cu.id "
                + "JOIN order_items oi ON oi.order_id = o.id "
                + "WHERE o.status <> 'CANCELLED' "
                + "GROUP BY cu.id, cu.full_name, cu.city "
                + "HAVING SUM(oi.quantity * oi.price) >= ? "
                + "ORDER BY total_spent DESC";
        return jdbc.query(sql, (rs, n) -> new CustomerStats(
                rs.getString("full_name"), rs.getString("city"),
                rs.getInt("orders_count"), rs.getBigDecimal("total_spent")), minTotal);
    }

    public List<StatusStats> ordersByStatus() {
        String sql = "SELECT status, COUNT(*) AS cnt, SUM(total) AS sum_total, ROUND(AVG(total), 2) AS avg_total "
                + "FROM order_totals GROUP BY status ORDER BY cnt DESC, status";
        return jdbc.query(sql, (rs, n) -> new StatusStats(
                rs.getString("status"), rs.getInt("cnt"),
                rs.getBigDecimal("sum_total"), rs.getBigDecimal("avg_total")));
    }
}
