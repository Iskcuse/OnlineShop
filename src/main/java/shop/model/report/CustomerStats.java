package shop.model.report;

import java.math.BigDecimal;

public record CustomerStats(String fullName, String city, int ordersCount, BigDecimal totalSpent) {
    @Override
    public String toString() {
        return String.format("%-20s %-10s заказов: %2d   потрачено: %12s сом",
                fullName, city, ordersCount, totalSpent.toPlainString());
    }
}
