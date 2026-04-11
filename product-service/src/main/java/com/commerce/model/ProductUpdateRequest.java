package com.commerce.model;

import java.math.BigDecimal;

public record ProductUpdateRequest(
    String name,
    String description,
    BigDecimal price,
    Integer stock
) {

}
