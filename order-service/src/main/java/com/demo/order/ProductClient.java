package com.demo.order;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Declarative HTTP client. "product-service" is resolved through Eureka
 * (no hard-coded host/port) and load-balanced client-side.
 */
@FeignClient(name = "product-service", fallbackFactory = ProductClientFallbackFactory.class)
public interface ProductClient {

    @PostMapping("/products/{id}/reserve")
    ProductDto reserve(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);
}
