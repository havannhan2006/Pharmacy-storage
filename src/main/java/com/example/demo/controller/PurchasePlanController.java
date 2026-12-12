package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/purchase-plans")
@CrossOrigin(origins = "*")
public class PurchasePlanController {

    private final PurchasePlanRepository planRepo;
    private final WarehouseRepository warehouseRepo;
    private final MedicineRepository medicineRepo;
    private final SupplierRepository supplierRepo;

    public PurchasePlanController(
            PurchasePlanRepository planRepo,
            WarehouseRepository warehouseRepo,
            MedicineRepository medicineRepo,
            SupplierRepository supplierRepo) {
        this.planRepo = planRepo;
        this.warehouseRepo = warehouseRepo;
        this.medicineRepo = medicineRepo;
        this.supplierRepo = supplierRepo;
    }

    public record PlanItemDTO(Long medicineId, Integer quantity, Long supplierId, String reason, String note) {}
    public record PlanDTO(String planCode, Long warehouseId, LocalDate planDate, String status, List<PlanItemDTO> items) {}

    @GetMapping
    public List<PurchasePlan> getAll(@RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return planRepo.findByStatusIgnoreCase(status);
        }
        return planRepo.findAll();
    }

    @GetMapping("/{id}")
    public PurchasePlan getById(@PathVariable Long id) {
        return planRepo.findById(id).orElseThrow();
    }

    @PostMapping
    public PurchasePlan create(@RequestBody PlanDTO dto) {
        PurchasePlan plan = new PurchasePlan();
        plan.setPlanCode(dto.planCode());
        plan.setWarehouse(warehouseRepo.findById(dto.warehouseId()).orElseThrow());
        plan.setPlanDate(dto.planDate() != null ? dto.planDate() : LocalDate.now());
        plan.setStatus(dto.status() != null ? dto.status() : "SUBMITTED");

        if (dto.items() != null) {
            for (PlanItemDTO itemDto : dto.items()) {
                PurchasePlanItem item = new PurchasePlanItem();
                item.setPlan(plan);
                item.setMedicine(medicineRepo.findById(itemDto.medicineId()).orElseThrow());
                item.setQuantity(itemDto.quantity());
                if (itemDto.supplierId() != null) {
                    item.setSupplier(supplierRepo.findById(itemDto.supplierId()).orElseThrow());
                }
                item.setReason(itemDto.reason());
                item.setNote(itemDto.note());
                plan.getItems().add(item);
            }
        }
        return planRepo.save(plan);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        planRepo.deleteById(id);
    }
}