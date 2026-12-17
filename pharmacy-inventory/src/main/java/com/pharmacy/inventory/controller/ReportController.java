package com.pharmacy.inventory.controller;

import com.pharmacy.inventory.dto.DailySalesReport;
import com.pharmacy.inventory.service.SaleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final SaleService service;

    public ReportController(SaleService service) { this.service = service; }

    /** GET /api/reports/daily-sales            -> today
     *  GET /api/reports/daily-sales?date=2026-12-17 */
    @GetMapping("/daily-sales")
    public DailySalesReport dailySales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.dailyReport(date != null ? date : LocalDate.now());
    }
}
