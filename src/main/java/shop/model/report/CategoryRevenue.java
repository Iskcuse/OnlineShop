package shop.model.report;

import java.math.BigDecimal;

public record CategoryRevenue(String category, int unitsSold, BigDecimal revenue) {
    @Override
    public String toString() {
        return String.format("%-15s продано: %3d шт.   выручка: %12s сом",
                category, unitsSold, revenue.toPlainString());
    }
}
