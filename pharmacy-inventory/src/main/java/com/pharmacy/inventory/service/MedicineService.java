package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dto.*;
import com.pharmacy.inventory.entity.Batch;
import com.pharmacy.inventory.entity.Medicine;
import com.pharmacy.inventory.exception.BusinessException;
import com.pharmacy.inventory.exception.ResourceNotFoundException;
import com.pharmacy.inventory.repository.BatchRepository;
import com.pharmacy.inventory.repository.MedicineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepo;
    private final BatchRepository batchRepo;

    public MedicineService(MedicineRepository medicineRepo, BatchRepository batchRepo) {
        this.medicineRepo = medicineRepo;
        this.batchRepo = batchRepo;
    }

    @Transactional
    public MedicineResponse create(MedicineRequest req) {
        if (req.batchNumber() == null || req.batchNumber().isBlank()
                || req.quantity() == null || req.expiryDate() == null) {
            throw new BusinessException("batchNumber, quantity and expiryDate are required when adding a medicine");
        }
        Medicine m = new Medicine();
        applyDetails(m, req);
        m.addBatch(new Batch(req.batchNumber().trim(), req.quantity(), req.expiryDate()));
        return toResponse(medicineRepo.save(m));
    }

    @Transactional
    public MedicineResponse update(Long id, MedicineRequest req) {
        Medicine m = find(id);
        applyDetails(m, req);
        if (req.batchNumber() != null && !req.batchNumber().isBlank()) {
            if (req.quantity() == null || req.expiryDate() == null) {
                throw new BusinessException("quantity and expiryDate are required when batchNumber is given");
            }
            upsertBatch(m, req.batchNumber().trim(), req.quantity(), req.expiryDate(), true);
        }
        return toResponse(medicineRepo.save(m));
    }

    /** Adds a new batch (restock). If the batch number already exists, its quantity is increased. */
    @Transactional
    public MedicineResponse addBatch(Long id, BatchRequest req) {
        Medicine m = find(id);
        upsertBatch(m, req.batchNumber().trim(), req.quantity(), req.expiryDate(), false);
        return toResponse(medicineRepo.save(m));
    }

    @Transactional(readOnly = true)
    public List<MedicineResponse> findAll() {
        return medicineRepo.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MedicineResponse findById(Long id) {
        return toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public List<MedicineResponse> lowStock() {
        return medicineRepo.findLowStock(LocalDate.now()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ExpiringBatchResponse> expiring(int days) {
        if (days < 0) throw new BusinessException("days cannot be negative");
        LocalDate today = LocalDate.now();
        return batchRepo.findExpiringBetween(today, today.plusDays(days)).stream()
                .map(b -> toExpiring(b, today)).toList();
    }

    @Transactional(readOnly = true)
    public List<ExpiringBatchResponse> expired() {
        LocalDate today = LocalDate.now();
        return batchRepo.findExpired(today).stream().map(b -> toExpiring(b, today)).toList();
    }

    // ---------- helpers ----------
    private Medicine find(Long id) {
        return medicineRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id " + id));
    }

    private void applyDetails(Medicine m, MedicineRequest req) {
        m.setName(req.name().trim());
        m.setManufacturer(req.manufacturer());
        m.setCategory(req.category());
        m.setPrice(req.price());
        if (req.lowStockThreshold() != null) m.setLowStockThreshold(req.lowStockThreshold());
    }

    private void upsertBatch(Medicine m, String batchNumber, int qty, LocalDate expiry, boolean replaceQuantity) {
        Batch existing = m.getBatches().stream()
                .filter(b -> b.getBatchNumber().equalsIgnoreCase(batchNumber)).findFirst().orElse(null);
        if (existing == null) {
            m.addBatch(new Batch(batchNumber, qty, expiry));
        } else {
            existing.setQuantity(replaceQuantity ? qty : existing.getQuantity() + qty);
            existing.setExpiryDate(expiry);
        }
    }

    private ExpiringBatchResponse toExpiring(Batch b, LocalDate today) {
        return new ExpiringBatchResponse(b.getMedicine().getId(), b.getMedicine().getName(), b.getId(),
                b.getBatchNumber(), b.getQuantity(), b.getExpiryDate(),
                ChronoUnit.DAYS.between(today, b.getExpiryDate()));
    }

    MedicineResponse toResponse(Medicine m) {
        LocalDate today = LocalDate.now();
        List<BatchResponse> batches = m.getBatches().stream()
                .sorted((a, b) -> a.getExpiryDate().compareTo(b.getExpiryDate()))
                .map(b -> new BatchResponse(b.getId(), b.getBatchNumber(), b.getQuantity(), b.getExpiryDate(),
                        b.getExpiryDate().isBefore(today)))
                .toList();
        int stock = m.getBatches().stream().filter(b -> !b.getExpiryDate().isBefore(today))
                .mapToInt(Batch::getQuantity).sum();
        return new MedicineResponse(m.getId(), m.getName(), m.getManufacturer(), m.getCategory(), m.getPrice(),
                m.getLowStockThreshold(), stock, stock <= m.getLowStockThreshold(), batches);
    }
}
