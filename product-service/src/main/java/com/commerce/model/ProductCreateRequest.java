package com.commerce.model;

import java.math.BigDecimal;

public record ProductCreateRequest(
    String name,
    String description,
    BigDecimal price,
    Integer stock
) {

}
