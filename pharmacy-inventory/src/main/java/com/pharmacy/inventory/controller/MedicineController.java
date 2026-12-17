package com.pharmacy.inventory.controller;

import com.pharmacy.inventory.dto.*;
import com.pharmacy.inventory.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineService service;

    public MedicineController(MedicineService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicineResponse create(@Valid @RequestBody MedicineRequest req) { return service.create(req); }

    @GetMapping
    public List<MedicineResponse> getAll() { return service.findAll(); }

    @GetMapping("/low-stock")
    public List<MedicineResponse> lowStock() { return service.lowStock(); }

    @GetMapping("/expiring")
    public List<ExpiringBatchResponse> expiring(@RequestParam(defaultValue = "30") int days) {
        return service.expiring(days);
    }

    @GetMapping("/expired")
    public List<ExpiringBatchResponse> expired() { return service.expired(); }

    @GetMapping("/{id}")
    public MedicineResponse getById(@PathVariable Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    public MedicineResponse update(@PathVariable Long id, @Valid @RequestBody MedicineRequest req) {
        return service.update(id, req);
    }

    @PostMapping("/{id}/batches")
    @ResponseStatus(HttpStatus.CREATED)
    public MedicineResponse addBatch(@PathVariable Long id, @Valid @RequestBody BatchRequest req) {
        return service.addBatch(id, req);
    }
}
