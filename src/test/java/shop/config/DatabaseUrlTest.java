package shop.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseUrlTest {
    @Test
    void parsesRenderUrl() {
        DatabaseUrl db = DatabaseUrl.parse("postgresql://shop:p%40ss+1@dpg-abc-a/shop_db");
        assertEquals("jdbc:postgresql://dpg-abc-a:5432/shop_db", db.jdbcUrl());
        assertEquals("shop", db.username());
        assertEquals("p@ss+1", db.password());
    }

    @Test
    void keepsPortAndParameters() {
        DatabaseUrl db = DatabaseUrl.parse("postgresql://u:p@host.example:6000/db?sslmode=require");
        assertEquals("jdbc:postgresql://host.example:6000/db?sslmode=require", db.jdbcUrl());
    }

    @Test
    void rejectsUrlWithoutPassword() {
        assertThrows(IllegalArgumentException.class, () -> DatabaseUrl.parse("postgresql://host/db"));
    }
}
