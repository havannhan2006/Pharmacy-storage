package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/purchase-requests")
@CrossOrigin(origins = "*")
public class PurchaseRequestController {

    private final PurchaseRequestRepository requestRepo;
    private final PurchasePlanRepository planRepo;
    private final WarehouseRepository warehouseRepo;
    private final MedicineRepository medicineRepo;
    private final SupplierRepository supplierRepo;

    public PurchaseRequestController(
            PurchaseRequestRepository requestRepo,
            PurchasePlanRepository planRepo,
            WarehouseRepository warehouseRepo,
            MedicineRepository medicineRepo,
            SupplierRepository supplierRepo) {
        this.requestRepo = requestRepo;
        this.planRepo = planRepo;
        this.warehouseRepo = warehouseRepo;
        this.medicineRepo = medicineRepo;
        this.supplierRepo = supplierRepo;
    }

    public record RequestItemDTO(Long medicineId, Integer quantity, Long supplierId) {}
    public record RequestDTO(String requestCode, Long planId, Long warehouseId, LocalDate requestDate, List<RequestItemDTO> items) {}
    public record ApprovalDTO(String status, String approverComment) {}

    // GET /api/purchase-requests  OR  /api/purchase-requests?status=PENDING
    @GetMapping
    public List<PurchaseRequest> getAll(@RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return requestRepo.findByStatusIgnoreCase(status);
        }
        return requestRepo.findAll();
    }

    @GetMapping("/{id}")
    public PurchaseRequest getById(@PathVariable Long id) {
        return requestRepo.findById(id).orElseThrow();
    }

    // Tab 3: Create Purchase Request
    @PostMapping
    public PurchaseRequest create(@RequestBody RequestDTO dto) {
        PurchaseRequest req = new PurchaseRequest();
        req.setRequestCode(dto.requestCode());
        if (dto.planId() != null) {
            req.setPlan(planRepo.findById(dto.planId()).orElseThrow());
        }
        req.setWarehouse(warehouseRepo.findById(dto.warehouseId()).orElseThrow());
        req.setRequestDate(dto.requestDate() != null ? dto.requestDate() : LocalDate.now());
        req.setStatus("PENDING");

        if (dto.items() != null) {
            for (RequestItemDTO itemDto : dto.items()) {
                PurchaseRequestItem item = new PurchaseRequestItem();
                item.setRequest(req);
                item.setMedicine(medicineRepo.findById(itemDto.medicineId()).orElseThrow());
                item.setQuantity(itemDto.quantity());
                if (itemDto.supplierId() != null) {
                    item.setSupplier(supplierRepo.findById(itemDto.supplierId()).orElseThrow());
                }
                req.getItems().add(item);
            }
        }
        return requestRepo.save(req);
    }

    // Tab 4: Approve / Send back for modification / Reject with comment
    @PatchMapping("/{id}/status")
    public PurchaseRequest updateStatus(@PathVariable Long id, @RequestBody ApprovalDTO dto) {
        PurchaseRequest req = requestRepo.findById(id).orElseThrow();
        if (dto.status() != null && !dto.status().isBlank()) {
            req.setStatus(dto.status().toUpperCase());
        }
        req.setApproverComment(dto.approverComment());
        return requestRepo.save(req);
    }

    // Tab 4: Hard-delete a rejected request
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        requestRepo.deleteById(id);
    }
}