package shop.web;

import shop.model.Product;

import java.math.BigDecimal;

/** Поля формы товара. */
public class ProductForm {
    private String name;
    private BigDecimal price;
    private int stock;
    private int categoryId;

    public static ProductForm of(Product p) {
        ProductForm form = new ProductForm();
        form.name = p.getName();
        form.price = p.getPrice();
        form.stock = p.getStock();
        form.categoryId = p.getCategory().getId();
        return form;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
}
