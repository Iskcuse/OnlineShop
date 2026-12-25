package shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import shop.config.DatabaseUrl;

@SpringBootApplication
public class ShopApplication {
    public static void main(String[] args) {
        DatabaseUrl.applyFromEnvironment();
        SpringApplication.run(ShopApplication.class, args);
    }
}
