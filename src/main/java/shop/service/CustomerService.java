package shop.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import shop.dao.CustomerDao;
import shop.model.Customer;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CustomerService {
    private final CustomerDao customerDao;

    public CustomerService(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    public List<Customer> search(String text) {
        return customerDao.search(text == null ? "" : text.trim());
    }

    public Customer getById(int id) {
        return customerDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Покупатель #" + id + " не найден"));
    }

    @Transactional
    public Customer add(String fullName, String email, String phone, String city) {
        Customer customer = new Customer(fullName, email, phone, city);
        try {
            return customerDao.create(customer);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("Покупатель с email " + customer.getEmail() + " уже есть");
        }
    }

    @Transactional
    public Customer update(int id, String fullName, String email, String phone, String city) {
        getById(id);
        Customer customer = new Customer(id, fullName, email, phone, city);
        try {
            customerDao.update(customer);
            return customer;
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("Email " + customer.getEmail() + " уже занят");
        }
    }

    @Transactional
    public void delete(int id) {
        getById(id);
        try {
            customerDao.delete(id);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("У покупателя есть заказы — удалить нельзя");
        }
    }
}
