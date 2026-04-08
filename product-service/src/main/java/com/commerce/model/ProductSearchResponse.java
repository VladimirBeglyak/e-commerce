package com.commerce.model;

import java.math.BigDecimal;

public record ProductSearchResponse(
    Long id,
    String name,
    String description,
    BigDecimal price
) {

}
