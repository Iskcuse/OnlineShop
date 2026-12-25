package shop.web;

import shop.model.Customer;

/**
 * Поля формы как их ввёл человек. Отдельный класс нужен, чтобы при ошибке
 * вернуть введённое на страницу: Customer с неверным email создать нельзя.
 */
public class CustomerForm {
    private String fullName;
    private String email;
    private String phone;
    private String city;

    public static CustomerForm of(Customer c) {
        CustomerForm form = new CustomerForm();
        form.fullName = c.getFullName();
        form.email = c.getEmail();
        form.phone = c.getPhone();
        form.city = c.getCity();
        return form;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}
