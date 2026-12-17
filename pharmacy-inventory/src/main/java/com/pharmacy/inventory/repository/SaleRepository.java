package com.pharmacy.inventory.repository;

import com.pharmacy.inventory.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findBySaleTimeGreaterThanEqualAndSaleTimeLessThanOrderBySaleTimeAsc(LocalDateTime from, LocalDateTime to);
}
