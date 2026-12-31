package com.back.domain.product.event;

public record ProductModifiedEvent(
    String id,
    String name,
    String description,
    String category
) {
}
