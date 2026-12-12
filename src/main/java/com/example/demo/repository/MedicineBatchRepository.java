package com.example.demo.repository;

import com.example.demo.model.MedicineBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MedicineBatchRepository extends JpaRepository<MedicineBatch, Long> {

    // Used by Tab 1 (Main Storage) to list batches sorted by earliest expiry first (FEFO)
    List<MedicineBatch> findByMedicineIdOrderByExpirationDateAsc(Long medicineId);

    // Used by Tab 1 to filter batches by warehouse
    List<MedicineBatch> findByWarehouseId(Long warehouseId);

    // Used by Tab 5 (ReceivingService) to check if a batch already exists before adding stock
    Optional<MedicineBatch> findByMedicineIdAndWarehouseIdAndLotNumber(
            Long medicineId,
            Long warehouseId,
            String lotNumber
    );
}