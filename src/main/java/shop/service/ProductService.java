package shop.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import shop.dao.CategoryDao;
import shop.dao.ProductDao;
import shop.model.Category;
import shop.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProductService {
    private final ProductDao productDao;
    private final CategoryDao categoryDao;

    public ProductService(ProductDao productDao, CategoryDao categoryDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
    }

    public List<Category> getCategories() {
        return categoryDao.findAll();
    }

    public Category getCategory(int id) {
        return categoryDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Категория #" + id + " не найдена"));
    }

    public List<Product> getAll() {
        return productDao.findAll();
    }

    public Optional<Product> findById(int id) {
        return productDao.findById(id);
    }

    public Product getById(int id) {
        return findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Товар #" + id + " не найден"));
    }

    public List<Product> search(String text, Integer categoryId, BigDecimal maxPrice) {
        if (maxPrice != null && maxPrice.signum() <= 0) {
            throw new IllegalArgumentException("Максимальная цена должна быть больше нуля");
        }
        return productDao.search(text == null ? "" : text.trim(), categoryId, maxPrice);
    }

    @Transactional
    public Category addCategory(String name) {
        Category category = new Category(null, name);
        try {
            return categoryDao.create(category);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("Категория «" + category.getName() + "» уже есть");
        }
    }

    @Transactional
    public Product add(String name, BigDecimal price, int stock, int categoryId) {
        return productDao.create(new Product(null, name, price, stock, getCategory(categoryId)));
    }

    @Transactional
    public Product update(int id, String name, BigDecimal price, int stock, int categoryId) {
        getById(id);
        Product product = new Product(id, name, price, stock, getCategory(categoryId));
        productDao.update(product);
        return product;
    }

    @Transactional
    public void delete(int id) {
        getById(id);
        try {
            productDao.delete(id);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("Товар уже есть в заказах — удалить нельзя. "
                    + "Поставьте остаток 0, чтобы снять с продажи.");
        }
    }
}
