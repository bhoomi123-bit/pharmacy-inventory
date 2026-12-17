package com.pharmacy.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DailySalesReport(LocalDate date, int totalTransactions, int totalUnitsSold, BigDecimal totalRevenue,
                               List<SaleResponse> sales) {
}
