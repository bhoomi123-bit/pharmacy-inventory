package com.pharmacy.inventory.dto;

import java.time.LocalDate;

public record BatchResponse(Long id, String batchNumber, int quantity, LocalDate expiryDate, boolean expired) {
}
