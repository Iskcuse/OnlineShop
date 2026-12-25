package shop.model.report;

import shop.model.OrderStatus;

import java.math.BigDecimal;

public record StatusStats(String status, int count, BigDecimal sum, BigDecimal average) {
    public String title() {
        return OrderStatus.valueOf(status).getTitle();
    }

    @Override
    public String toString() {
        return String.format("%-10s заказов: %2d   сумма: %12s   средний чек: %10s сом",
                status, count, sum.toPlainString(), average.toPlainString());
    }
}
