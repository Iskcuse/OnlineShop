package shop.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Render отдаёт адрес базы одной строкой: postgresql://user:password@host/db.
 * JDBC такой формат не понимает, поэтому разбираем её на url, логин и пароль.
 */
public record DatabaseUrl(String jdbcUrl, String username, String password) {

    /** Если переменной DATABASE_URL нет (локальный запуск), ничего не меняем. */
    public static void applyFromEnvironment() {
        String value = System.getenv("DATABASE_URL");
        if (value == null || value.isBlank()) {
            return;
        }
        DatabaseUrl db = parse(value.trim());
        System.setProperty("spring.datasource.url", db.jdbcUrl());
        System.setProperty("spring.datasource.username", db.username());
        System.setProperty("spring.datasource.password", db.password());
    }

    static DatabaseUrl parse(String value) {
        URI uri = URI.create(value);
        String userInfo = uri.getRawUserInfo();
        if (uri.getHost() == null || userInfo == null || !userInfo.contains(":")) {
            // Саму строку не печатаем: в ней пароль
            throw new IllegalArgumentException(
                    "DATABASE_URL должен иметь вид postgresql://user:password@host/db");
        }
        int colon = userInfo.indexOf(':');
        int port = uri.getPort() == -1 ? 5432 : uri.getPort();
        String query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();
        return new DatabaseUrl(
                "jdbc:postgresql://" + uri.getHost() + ":" + port + uri.getRawPath() + query,
                decode(userInfo.substring(0, colon)),
                decode(userInfo.substring(colon + 1)));
    }

    private static String decode(String s) {
        // URLDecoder превращает + в пробел, а в пароле это обычный символ
        return URLDecoder.decode(s.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
