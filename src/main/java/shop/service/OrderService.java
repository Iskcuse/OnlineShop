package shop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import shop.dao.CustomerDao;
import shop.dao.OrderDao;
import shop.dao.ProductDao;
import shop.model.Customer;
import shop.model.Order;
import shop.model.OrderItem;
import shop.model.OrderStatus;
import shop.model.Product;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * readOnly = true — для методов чтения. Методы, которые меняют данные,
 * помечены своим @Transactional: любое RuntimeException откатывает всё, что они сделали.
 */
@Service
@Transactional(readOnly = true)
public class OrderService {
    private final OrderDao orderDao;
    private final CustomerDao customerDao;
    private final ProductDao productDao;

    public OrderService(OrderDao orderDao, CustomerDao customerDao, ProductDao productDao) {
        this.orderDao = orderDao;
        this.customerDao = customerDao;
        this.productDao = productDao;
    }

    public Order getById(int id) {
        return orderDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Заказ #" + id + " не найден"));
    }

    public List<Order> getAll() {
        return orderDao.findAll();
    }

    public List<Order> getByCustomer(int customerId) {
        return orderDao.findByCustomer(customerId);
    }

    /**
     * Оформление заказа с сайта — одна транзакция:
     * новый покупатель, заказ, списание со склада и позиции.
     * Если товара не хватило, не сохранится ничего, даже покупатель.
     *
     * @param cart ID товара → количество
     */
    @Transactional
    public Order checkout(Customer contact, Map<Integer, Integer> cart) {
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Корзина пуста");
        }
        // Покупатель с таким email уже есть — заказ добавляется ему, его данные не меняем
        Customer customer = customerDao.findByEmail(contact.getEmail())
                .orElseGet(() -> customerDao.create(contact));

        Order order = new Order(customer);
        orderDao.insertOrder(order);

        // TreeMap: все заказы списывают товары в порядке ID, поэтому не блокируют друг друга намертво
        for (Map.Entry<Integer, Integer> entry : new TreeMap<>(cart).entrySet()) {
            Product product = productDao.findById(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Товар #" + entry.getKey() + " не найден"));
            OrderItem item = new OrderItem(product, entry.getValue(), product.getPrice());
            if (!productDao.takeFromStock(product.getId(), item.getQuantity())) {
                throw new IllegalStateException("«" + product.getName() + "»: на складе нет "
                        + item.getQuantity() + " шт.");
            }
            order.addItem(item);
            orderDao.insertItem(order.getId(), item);
        }
        return order;
    }

    /** Смена статуса. При отмене товар возвращается на склад в той же транзакции. */
    @Transactional
    public Order changeStatus(int orderId, OrderStatus next) {
        // Без блокировки два одновременных «Отменить» вернули бы товар на склад дважды
        orderDao.lock(orderId);
        Order order = getById(orderId);
        order.setStatus(next);
        if (next == OrderStatus.CANCELLED) {
            productDao.returnToStock(orderId);
        }
        orderDao.updateStatus(orderId, next);
        return order;
    }
}
