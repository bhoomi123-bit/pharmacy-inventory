package com.pharmacy.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * POST: batchNumber, quantity and expiryDate are required (the first batch).
 * PUT : they are optional; if batchNumber is given, that batch is updated (or created).
 */
public record MedicineRequest(
        @NotBlank(message = "name is required") String name,
        String manufacturer,
        String category,
        @NotNull(message = "price is required") @DecimalMin(value = "0.0", message = "price cannot be negative") BigDecimal price,
        @Min(value = 0, message = "lowStockThreshold cannot be negative") Integer lowStockThreshold,
        String batchNumber,
        @Min(value = 0, message = "quantity cannot be negative") Integer quantity,
        LocalDate expiryDate) {
}
