package shop.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import shop.model.OrderStatus;
import shop.service.CustomerService;
import shop.service.OrderService;
import shop.service.ProductService;
import shop.service.ReportService;

import java.math.BigDecimal;

/** Админка: то, что раньше было в консольном меню. Доступ закрыт в SecurityConfig. */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private final CustomerService customers;
    private final ProductService products;
    private final OrderService orders;
    private final ReportService reports;

    public AdminController(CustomerService customers, ProductService products,
                           OrderService orders, ReportService reports) {
        this.customers = customers;
        this.products = products;
        this.orders = orders;
        this.reports = reports;
    }

    @GetMapping
    public String index() {
        return "redirect:/admin/orders";
    }

    // ---------- Заказы ----------

    @GetMapping("/orders")
    public String orders(@RequestParam(name = "customerId", required = false) Integer customerId, Model model) {
        if (customerId == null) {
            model.addAttribute("orders", orders.getAll());
        } else {
            model.addAttribute("customer", customers.getById(customerId));
            model.addAttribute("orders", orders.getByCustomer(customerId));
        }
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String changeStatus(@PathVariable("id") int id, @RequestParam("status") OrderStatus status,
                               RedirectAttributes redirect) {
        return run(redirect, "/admin/orders", "Заказ №" + id + ": статус «" + status.getTitle() + "»",
                () -> orders.changeStatus(id, status));
    }

    // ---------- Товары ----------

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", products.getAll());
        model.addAttribute("categories", products.getCategories());
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        return productForm(null, new ProductForm(), model);
    }

    @GetMapping("/products/{id}")
    public String editProduct(@PathVariable("id") int id, Model model) {
        return productForm(id, ProductForm.of(products.getById(id)), model);
    }

    @PostMapping("/products/new")
    public String createProduct(@ModelAttribute("form") ProductForm form, Model model, RedirectAttributes redirect) {
        return saveProduct(null, form, model, redirect);
    }

    @PostMapping("/products/{id}")
    public String updateProduct(@PathVariable("id") int id, @ModelAttribute("form") ProductForm form,
                                Model model, RedirectAttributes redirect) {
        return saveProduct(id, form, model, redirect);
    }

    private String saveProduct(Integer id, ProductForm form, Model model, RedirectAttributes redirect) {
        try {
            if (id == null) {
                products.add(form.getName(), form.getPrice(), form.getStock(), form.getCategoryId());
            } else {
                products.update(id, form.getName(), form.getPrice(), form.getStock(), form.getCategoryId());
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return productForm(id, form, model);
        }
        redirect.addFlashAttribute("message", "Товар сохранён");
        return "redirect:/admin/products";
    }

    private String productForm(Integer id, ProductForm form, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("form", form);
        model.addAttribute("categories", products.getCategories());
        return "admin/product-form";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable("id") int id, RedirectAttributes redirect) {
        return run(redirect, "/admin/products", "Товар удалён", () -> products.delete(id));
    }

    @PostMapping("/categories")
    public String addCategory(@RequestParam("name") String name, RedirectAttributes redirect) {
        return run(redirect, "/admin/products", "Категория добавлена", () -> products.addCategory(name));
    }

    // ---------- Покупатели ----------

    @GetMapping("/customers")
    public String customers(@RequestParam(name = "q", required = false) String q, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("customers", customers.search(q));
        return "admin/customers";
    }

    @GetMapping("/customers/new")
    public String newCustomer(Model model) {
        return customerForm(null, new CustomerForm(), model);
    }

    @GetMapping("/customers/{id}")
    public String editCustomer(@PathVariable("id") int id, Model model) {
        return customerForm(id, CustomerForm.of(customers.getById(id)), model);
    }

    @PostMapping("/customers/new")
    public String createCustomer(@ModelAttribute("form") CustomerForm form, Model model, RedirectAttributes redirect) {
        return saveCustomer(null, form, model, redirect);
    }

    @PostMapping("/customers/{id}")
    public String updateCustomer(@PathVariable("id") int id, @ModelAttribute("form") CustomerForm form,
                                 Model model, RedirectAttributes redirect) {
        return saveCustomer(id, form, model, redirect);
    }

    private String saveCustomer(Integer id, CustomerForm form, Model model, RedirectAttributes redirect) {
        try {
            if (id == null) {
                customers.add(form.getFullName(), form.getEmail(), form.getPhone(), form.getCity());
            } else {
                customers.update(id, form.getFullName(), form.getEmail(), form.getPhone(), form.getCity());
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return customerForm(id, form, model);
        }
        redirect.addFlashAttribute("message", "Покупатель сохранён");
        return "redirect:/admin/customers";
    }

    private String customerForm(Integer id, CustomerForm form, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("form", form);
        return "admin/customer-form";
    }

    @PostMapping("/customers/{id}/delete")
    public String deleteCustomer(@PathVariable("id") int id, RedirectAttributes redirect) {
        return run(redirect, "/admin/customers", "Покупатель удалён", () -> customers.delete(id));
    }

    // ---------- Отчёты ----------

    @GetMapping("/reports")
    public String reports(@RequestParam(name = "minTotal", defaultValue = "0") BigDecimal minTotal, Model model) {
        model.addAttribute("minTotal", minTotal);
        model.addAttribute("revenue", reports.revenueByCategory());
        model.addAttribute("top", reports.topCustomers(minTotal));
        model.addAttribute("byStatus", reports.ordersByStatus());
        return "admin/reports";
    }

    /** Выполняет действие и возвращает на страницу с сообщением об успехе или ошибке. */
    private static String run(RedirectAttributes redirect, String page, String success, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("message", success);
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + page;
    }
}
