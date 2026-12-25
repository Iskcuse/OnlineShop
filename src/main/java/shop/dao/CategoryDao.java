package shop.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import shop.model.Category;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoryDao {
    private final JdbcTemplate jdbc;

    public CategoryDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Category create(Category c) {
        c.setId(jdbc.queryForObject(
                "INSERT INTO categories (name) VALUES (?) RETURNING id", Integer.class, c.getName()));
        return c;
    }

    public Optional<Category> findById(int id) {
        return jdbc.query("SELECT id, name FROM categories WHERE id = ?", CategoryDao::map, id)
                .stream().findFirst();
    }

    public List<Category> findAll() {
        return jdbc.query("SELECT id, name FROM categories ORDER BY id", CategoryDao::map);
    }

    private static Category map(ResultSet rs, int rowNum) throws SQLException {
        return new Category(rs.getInt("id"), rs.getString("name"));
    }
}
