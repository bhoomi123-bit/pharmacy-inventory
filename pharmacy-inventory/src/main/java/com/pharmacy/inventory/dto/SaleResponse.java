package com.pharmacy.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(Long id, LocalDateTime saleTime, String customerName, BigDecimal totalAmount,
                           List<SaleLineResponse> items) {
}
