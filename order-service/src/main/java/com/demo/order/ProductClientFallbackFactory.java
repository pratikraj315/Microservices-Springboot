package com.demo.order;

import feign.FeignException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Resilience pattern: when product-service is down/slow (or the circuit is OPEN),
 * fail fast with a clean 503 instead of hanging or leaking a stack trace.
 * Business errors (4xx, e.g. "not enough stock") are re-thrown untouched.
 */
@Component
public class ProductClientFallbackFactory implements FallbackFactory<ProductClient> {

    @Override
    public ProductClient create(Throwable cause) {
        return (id, quantity) -> {
            if (cause instanceof FeignException fe && fe.status() >= 400 && fe.status() < 500) {
                throw fe;
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Product service is currently unavailable, please try again later");
        };
    }
}
