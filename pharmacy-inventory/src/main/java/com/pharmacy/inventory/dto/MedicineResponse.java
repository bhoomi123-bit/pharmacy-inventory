package com.pharmacy.inventory.dto;

import java.math.BigDecimal;
import java.util.List;

/** totalStock counts only non-expired (sellable) units. */
public record MedicineResponse(Long id, String name, String manufacturer, String category, BigDecimal price,
                               int lowStockThreshold, int totalStock, boolean lowStock, List<BatchResponse> batches) {
}
