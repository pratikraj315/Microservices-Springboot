package com.demo.order;

import java.math.BigDecimal;

public record ProductDto(Long id, String name, BigDecimal price, int stock) {}
