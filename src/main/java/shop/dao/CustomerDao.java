package shop.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import shop.model.Customer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class CustomerDao {
    private static final String SELECT = "SELECT id, full_name, email, phone, city FROM customers ";

    private final JdbcTemplate jdbc;

    public CustomerDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Customer create(Customer c) {
        String sql = "INSERT INTO customers (full_name, email, phone, city) VALUES (?, ?, ?, ?) RETURNING id";
        c.setId(jdbc.queryForObject(sql, Integer.class,
                c.getFullName(), c.getEmail(), c.getPhone(), c.getCity()));
        return c;
    }

    public Optional<Customer> findById(int id) {
        return jdbc.query(SELECT + "WHERE id = ?", CustomerDao::map, id).stream().findFirst();
    }

    public Optional<Customer> findByEmail(String email) {
        return jdbc.query(SELECT + "WHERE email = ?", CustomerDao::map, email).stream().findFirst();
    }

    public List<Customer> search(String text) {
        String pattern = "%" + text + "%";
        return jdbc.query(SELECT + "WHERE full_name ILIKE ? OR email ILIKE ? ORDER BY id",
                CustomerDao::map, pattern, pattern);
    }

    public boolean update(Customer c) {
        return jdbc.update("UPDATE customers SET full_name = ?, email = ?, phone = ?, city = ? WHERE id = ?",
                c.getFullName(), c.getEmail(), c.getPhone(), c.getCity(), c.getId()) == 1;
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM customers WHERE id = ?", id) == 1;
    }

    static Customer map(ResultSet rs, int rowNum) throws SQLException {
        return new Customer(
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("city"));
    }
}
