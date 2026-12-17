package com.demo.order;

import feign.FeignException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository repo;
    private final ProductClient productClient;

    public OrderController(OrderRepository repo, ProductClient productClient) {
        this.repo = repo;
        this.productClient = productClient;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order place(@RequestBody OrderRequest req) {
        try {
            // synchronous service-to-service call: reserve stock in product-service
            ProductDto product = productClient.reserve(req.productId(), req.quantity());
            BigDecimal total = product.price().multiply(BigDecimal.valueOf(req.quantity()));
            return repo.save(new Order(req.productId(), req.quantity(), total, "CONFIRMED"));
        } catch (FeignException e) {
            // propagate the downstream business error (404 / 409) to our caller
            throw new ResponseStatusException(HttpStatus.valueOf(e.status()),
                    "Could not place order: " + e.getMessage());
        }
    }

    @GetMapping
    public List<Order> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    public Order one(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Order " + id + " not found"));
    }
}
