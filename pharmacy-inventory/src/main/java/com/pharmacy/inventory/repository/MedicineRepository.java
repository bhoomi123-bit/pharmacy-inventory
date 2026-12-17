package com.pharmacy.inventory.repository;

import com.pharmacy.inventory.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    /** Medicines whose NON-EXPIRED stock is at or below their low-stock threshold. */
    @Query("select m from Medicine m where " +
           "(select coalesce(sum(b.quantity), 0L) from Batch b where b.medicine = m and b.expiryDate >= :today) " +
           "<= m.lowStockThreshold order by m.name")
    List<Medicine> findLowStock(@Param("today") LocalDate today);
}
