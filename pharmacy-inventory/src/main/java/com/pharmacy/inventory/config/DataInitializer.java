package com.pharmacy.inventory.config;

import com.pharmacy.inventory.entity.Admin;
import com.pharmacy.inventory.entity.Batch;
import com.pharmacy.inventory.entity.Medicine;
import com.pharmacy.inventory.repository.AdminRepository;
import com.pharmacy.inventory.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(AdminRepository admins, MedicineRepository medicines, PasswordEncoder encoder,
                           @Value("${app.admin.username}") String user, @Value("${app.admin.password}") String pass) {
        return args -> {
            if (admins.findByUsername(user).isEmpty()) {
                admins.save(new Admin(user, encoder.encode(pass), "Pharmacy Administrator"));
            }
            if (medicines.count() == 0) {
                LocalDate t = LocalDate.now();
                medicines.save(med("Paracetamol 500mg", "Cipla", "Analgesic", "2.50", 50, "PCM-001", 200, t.plusMonths(14)));
                medicines.save(med("Amoxicillin 250mg", "Sun Pharma", "Antibiotic", "8.00", 30, "AMX-114", 25, t.plusDays(20)));
                medicines.save(med("Cetirizine 10mg", "Dr. Reddy's", "Antihistamine", "3.25", 20, "CTZ-077", 60, t.plusMonths(9)));
                Medicine old = med("Cough Syrup 100ml", "Dabur", "Cough & Cold", "55.00", 10, "CSY-020", 15, t.minusDays(10));
                old.addBatch(new Batch("CSY-031", 40, t.plusMonths(6)));
                medicines.save(old);
            }
        };
    }

    private Medicine med(String name, String mfr, String cat, String price, int threshold,
                         String batch, int qty, LocalDate expiry) {
        Medicine m = new Medicine();
        m.setName(name); m.setManufacturer(mfr); m.setCategory(cat);
        m.setPrice(new BigDecimal(price)); m.setLowStockThreshold(threshold);
        m.addBatch(new Batch(batch, qty, expiry));
        return m;
    }
}
