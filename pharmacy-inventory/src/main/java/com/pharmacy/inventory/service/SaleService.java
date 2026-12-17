package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dto.*;
import com.pharmacy.inventory.entity.*;
import com.pharmacy.inventory.exception.BusinessException;
import com.pharmacy.inventory.exception.ResourceNotFoundException;
import com.pharmacy.inventory.repository.BatchRepository;
import com.pharmacy.inventory.repository.MedicineRepository;
import com.pharmacy.inventory.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SaleService {

    private final SaleRepository saleRepo;
    private final MedicineRepository medicineRepo;
    private final BatchRepository batchRepo;

    public SaleService(SaleRepository saleRepo, MedicineRepository medicineRepo, BatchRepository batchRepo) {
        this.saleRepo = saleRepo;
        this.medicineRepo = medicineRepo;
        this.batchRepo = batchRepo;
    }

    /**
     * Records a sale. Stock is reduced automatically, taking from the batch that expires first (FEFO).
     * Expired batches are never used. If non-expired stock is insufficient, the whole sale is rejected
     * and rolled back.
     */
    @Transactional
    public SaleResponse createSale(SaleRequest req) {
        LocalDate today = LocalDate.now();
        Sale sale = new Sale();
        sale.setSaleTime(LocalDateTime.now());
        sale.setCustomerName(req.customerName());
        BigDecimal total = BigDecimal.ZERO;

        for (SaleItemRequest item : req.items()) {
            Medicine med = medicineRepo.findById(item.medicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id " + item.medicineId()));

            List<Batch> batches = batchRepo.findSellableBatches(med.getId(), today);
            int available = batches.stream().mapToInt(Batch::getQuantity).sum();
            if (available < item.quantity()) {
                boolean hasExpired = !batchRepo.findExpired(today).stream()
                        .filter(b -> b.getMedicine().getId().equals(med.getId())).toList().isEmpty();
                throw new BusinessException("Cannot sell " + item.quantity() + " x '" + med.getName()
                        + "': only " + available + " non-expired unit(s) available"
                        + (hasExpired ? " (expired batches cannot be sold)" : ""));
            }

            int remaining = item.quantity();
            for (Batch batch : batches) {
                if (remaining == 0) break;
                int take = Math.min(remaining, batch.getQuantity());
                batch.setQuantity(batch.getQuantity() - take);   // automatic stock reduction
                remaining -= take;

                SaleDetails d = new SaleDetails();
                d.setMedicine(med);
                d.setBatch(batch);
                d.setQuantity(take);
                d.setUnitPrice(med.getPrice());
                d.setSubtotal(med.getPrice().multiply(BigDecimal.valueOf(take)));
                sale.addDetail(d);
                total = total.add(d.getSubtotal());
            }
        }
        sale.setTotalAmount(total);
        return toResponse(saleRepo.save(sale));
    }

    @Transactional(readOnly = true)
    public DailySalesReport dailyReport(LocalDate date) {
        List<Sale> sales = saleRepo.findBySaleTimeGreaterThanEqualAndSaleTimeLessThanOrderBySaleTimeAsc(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        List<SaleResponse> responses = sales.stream().map(this::toResponse).toList();
        int units = sales.stream().flatMap(s -> s.getDetails().stream()).mapToInt(SaleDetails::getQuantity).sum();
        BigDecimal revenue = sales.stream().map(Sale::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DailySalesReport(date, sales.size(), units, revenue, responses);
    }

    private SaleResponse toResponse(Sale s) {
        List<SaleLineResponse> lines = s.getDetails().stream()
                .map(d -> new SaleLineResponse(d.getMedicine().getId(), d.getMedicine().getName(),
                        d.getBatch().getBatchNumber(), d.getBatch().getExpiryDate(), d.getQuantity(),
                        d.getUnitPrice(), d.getSubtotal()))
                .toList();
        return new SaleResponse(s.getId(), s.getSaleTime(), s.getCustomerName(), s.getTotalAmount(), lines);
    }
}
