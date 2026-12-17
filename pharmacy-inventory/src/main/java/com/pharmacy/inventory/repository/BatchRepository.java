package com.pharmacy.inventory.repository;

import com.pharmacy.inventory.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BatchRepository extends JpaRepository<Batch, Long> {

    Optional<Batch> findByMedicineIdAndBatchNumber(Long medicineId, String batchNumber);

    /** Sellable batches (in stock, not expired), earliest expiry first (FEFO). */
    @Query("select b from Batch b where b.medicine.id = :medicineId and b.quantity > 0 " +
           "and b.expiryDate >= :today order by b.expiryDate asc, b.id asc")
    List<Batch> findSellableBatches(@Param("medicineId") Long medicineId, @Param("today") LocalDate today);

    /** Batches in stock that expire between the two dates (inclusive). */
    @Query("select b from Batch b join fetch b.medicine where b.quantity > 0 " +
           "and b.expiryDate >= :from and b.expiryDate <= :to order by b.expiryDate asc")
    List<Batch> findExpiringBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Batches still in stock whose expiry date has already passed. */
    @Query("select b from Batch b join fetch b.medicine where b.quantity > 0 " +
           "and b.expiryDate < :today order by b.expiryDate asc")
    List<Batch> findExpired(@Param("today") LocalDate today);
}
