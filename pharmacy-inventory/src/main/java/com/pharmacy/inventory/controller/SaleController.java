package com.pharmacy.inventory.controller;

import com.pharmacy.inventory.dto.SaleRequest;
import com.pharmacy.inventory.dto.SaleResponse;
import com.pharmacy.inventory.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService service;

    public SaleController(SaleService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse create(@Valid @RequestBody SaleRequest req) { return service.createSale(req); }
}
