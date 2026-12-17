package com.pharmacy.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SaleLineResponse(Long medicineId, String medicineName, String batchNumber, LocalDate expiryDate,
                               int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
}
