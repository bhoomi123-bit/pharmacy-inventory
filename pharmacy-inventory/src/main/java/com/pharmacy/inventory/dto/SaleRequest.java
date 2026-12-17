package com.pharmacy.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record SaleRequest(String customerName,
                          @NotEmpty(message = "at least one item is required") List<@Valid SaleItemRequest> items) {
}
