package com.demo.product;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ProductServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }

    // seed data so you can test immediately
    @Bean
    CommandLineRunner seed(ProductRepository repo) {
        return args -> {
            repo.save(new Product("Laptop", new BigDecimal("55000.00"), 10));
            repo.save(new Product("Phone", new BigDecimal("20000.00"), 25));
            repo.save(new Product("Headphones", new BigDecimal("1500.00"), 100));
        };
    }
}
