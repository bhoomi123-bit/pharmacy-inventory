package com.pharmacy.inventory.dto;

import java.time.LocalDate;

/** daysToExpiry is negative if the batch has already expired. */
public record ExpiringBatchResponse(Long medicineId, String medicineName, Long batchId, String batchNumber,
                                    int quantity, LocalDate expiryDate, long daysToExpiry) {
}
