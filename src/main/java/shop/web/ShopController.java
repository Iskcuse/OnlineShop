package shop.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import shop.model.Customer;
import shop.model.Order;
import shop.model.Product;
import shop.service.OrderService;
import shop.service.ProductService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Страницы для покупателя: каталог, корзина, оформление заказа. */
@Controller
public class ShopController {
    private final ProductService products;
    private final OrderService orders;
    private final Cart cart;

    public ShopController(ProductService products, OrderService orders, Cart cart) {
        this.products = products;
        this.orders = orders;
        this.cart = cart;
    }

    @GetMapping("/")
    public String catalog(@RequestParam(name = "q", required = false) String q,
                          @RequestParam(name = "categoryId", required = false) Integer categoryId,
                          @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
                          Model model) {
        model.addAttribute("q", q);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("categories", products.getCategories());
        try {
            model.addAttribute("products", products.search(q, categoryId, maxPrice));
        } catch (IllegalArgumentException e) {
            model.addAttribute("products", List.of());
            model.addAttribute("error", e.getMessage());
        }
        return "catalog";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam("productId") int productId,
                            @RequestParam(name = "quantity", defaultValue = "1") int quantity,
                            @RequestParam(name = "q", required = false) String q,
                            @RequestParam(name = "categoryId", required = false) String categoryId,
                            @RequestParam(name = "maxPrice", required = false) String maxPrice,
                            RedirectAttributes redirect) {
        try {
            Product product = products.getById(productId);
            cart.add(productId, quantity);
            redirect.addFlashAttribute("message", "«" + product.getName() + "» в корзине");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        // Возвращаемся к тем же результатам поиска
        redirect.addAttribute("q", q == null ? "" : q);
        redirect.addAttribute("categoryId", categoryId == null ? "" : categoryId);
        redirect.addAttribute("maxPrice", maxPrice == null ? "" : maxPrice);
        return "redirect:/";
    }

    @GetMapping("/cart")
    public String cart(Model model) {
        return showCart(new CustomerForm(), model);
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam("productId") int productId,
                             @RequestParam("quantity") int quantity,
                             RedirectAttributes redirect) {
        try {
            cart.setQuantity(products.getById(productId).getId(), quantity);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam("productId") int productId) {
        cart.remove(productId);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(@ModelAttribute("form") CustomerForm form, Model model, RedirectAttributes redirect) {
        try {
            Customer contact = new Customer(form.getFullName(), form.getEmail(), form.getPhone(), form.getCity());
            Order order = orders.checkout(contact, cart.getItems());
            cart.clear();
            // Flash-атрибуты живут до следующей страницы: чужой заказ по номеру не открыть
            redirect.addFlashAttribute("order", order);
            return "redirect:/order-done";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return showCart(form, model);
        }
    }

    @GetMapping("/order-done")
    public String orderDone(Model model) {
        return model.containsAttribute("order") ? "order-done" : "redirect:/";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** Render открывает этот адрес, чтобы понять, что приложение работает. */
    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "ok";
    }

    private String showCart(CustomerForm form, Model model) {
        List<CartLine> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> entry : cart.getItems().entrySet()) {
            Optional<Product> product = products.findById(entry.getKey());
            if (product.isEmpty()) {
                cart.remove(entry.getKey()); // товар удалили из каталога
                continue;
            }
            CartLine line = new CartLine(product.get(), entry.getValue());
            lines.add(line);
            total = total.add(line.subtotal());
        }
        model.addAttribute("form", form);
        model.addAttribute("lines", lines);
        model.addAttribute("total", total);
        return "cart";
    }
}
