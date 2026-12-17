package com.pharmacy.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record BatchRequest(
        @NotBlank(message = "batchNumber is required") String batchNumber,
        @NotNull(message = "quantity is required") @Min(value = 0, message = "quantity cannot be negative") Integer quantity,
        @NotNull(message = "expiryDate is required") LocalDate expiryDate) {
}
