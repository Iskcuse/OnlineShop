package shop.model;

import java.util.Objects;

public class Customer {
    private Integer id;
    private String fullName;
    private String email;
    private String phone;
    private String city;

    public Customer(String fullName, String email, String phone, String city) {
        setFullName(fullName);
        setEmail(email);
        setPhone(phone);
        setCity(city);
    }

    public Customer(Integer id, String fullName, String email, String phone, String city) {
        this(fullName, email, phone, city);
        this.id = id;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getFullName() { return fullName; }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        if (fullName.trim().length() > 100) {
            throw new IllegalArgumentException("Имя длиннее 100 символов");
        }
        this.fullName = fullName.trim();
    }

    public String getEmail() { return email; }

    public void setEmail(String email) {
        if (email == null || !email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Некорректный email: " + email);
        }
        if (email.trim().length() > 100) {
            throw new IllegalArgumentException("Email длиннее 100 символов");
        }
        this.email = email.trim().toLowerCase();
    }

    public String getPhone() { return phone; }

    public void setPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            this.phone = null;
            return;
        }
        if (!phone.trim().matches("\\+?[0-9]{6,15}")) {
            throw new IllegalArgumentException("Телефон: только цифры и +, от 6 до 15 символов");
        }
        this.phone = phone.trim();
    }

    public String getCity() { return city; }

    public void setCity(String city) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Город не может быть пустым");
        }
        if (city.trim().length() > 50) {
            throw new IllegalArgumentException("Название города длиннее 50 символов");
        }
        this.city = city.trim();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Customer other = (Customer) obj;
        return Objects.equals(email, other.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        return String.format("#%d %s <%s>, %s%s", id, fullName, email, city,
                phone == null ? "" : ", тел. " + phone);
    }
}
