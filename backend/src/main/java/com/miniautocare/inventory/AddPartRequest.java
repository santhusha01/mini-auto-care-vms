package com.miniautocare.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddPartRequest(
        @NotNull(message = "Item ID is required")
        Long itemId,

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        Integer quantity
) {
}
