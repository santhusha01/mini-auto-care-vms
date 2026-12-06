package com.miniautocare.inventory;

import java.math.BigDecimal;

public record JobCardPartResponse(
        Long id,
        Long jobCardId,
        Long itemId,
        String itemName,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal
) {
}
