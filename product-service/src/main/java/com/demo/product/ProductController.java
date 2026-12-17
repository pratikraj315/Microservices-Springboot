package com.demo.product;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository repo;

    public ProductController(ProductRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Product> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    public Product one(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@RequestBody Product p) { return repo.save(p); }

    /** Called by order-service (service-to-service). Decrements stock atomically. */
    @PostMapping("/{id}/reserve")
    @Transactional
    public Product reserve(@PathVariable Long id, @RequestParam int quantity) {
        Product p = one(id);
        if (quantity <= 0 || p.getStock() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Insufficient stock for product " + id + " (available: " + p.getStock() + ")");
        }
        p.setStock(p.getStock() - quantity);
        return p;
    }
}
