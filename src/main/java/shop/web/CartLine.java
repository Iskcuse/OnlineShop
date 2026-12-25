package shop.web;

import shop.model.Product;

import java.math.BigDecimal;

/** Строка корзины для показа на странице. */
public record CartLine(Product product, int quantity) {
    public BigDecimal subtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public boolean enough() {
        return quantity <= product.getStock();
    }
}
