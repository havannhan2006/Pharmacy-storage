package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class InventoryController {

    private final MedicineRepository medicineRepo;
    private final MedicineBatchRepository batchRepo;
    private final WarehouseRepository warehouseRepo;
    private final SupplierRepository supplierRepo;

    public InventoryController(
            MedicineRepository medicineRepo,
            MedicineBatchRepository batchRepo,
            WarehouseRepository warehouseRepo,
            SupplierRepository supplierRepo) {
        this.medicineRepo = medicineRepo;
        this.batchRepo = batchRepo;
        this.warehouseRepo = warehouseRepo;
        this.supplierRepo = supplierRepo;
    }

    // GET /api/medicines  OR  /api/medicines?search=Hapacol  OR  /api/medicines?controlType=NARCOTIC
    @GetMapping("/medicines")
    public List<Medicine> getMedicines(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String controlType) {
        if (search != null && !search.isBlank()) {
            return medicineRepo.findByNameContainingIgnoreCaseOrActiveIngredientContainingIgnoreCase(search, search);
        }
        if (controlType != null && !controlType.isBlank()) {
            return medicineRepo.findByControlTypeIgnoreCase(controlType);
        }
        return medicineRepo.findAll();
    }

    // GET /api/medicines/1/batches
    @GetMapping("/medicines/{id}/batches")
    public List<MedicineBatch> getBatchesByMedicine(@PathVariable Long id) {
        return batchRepo.findByMedicineIdOrderByExpirationDateAsc(id);
    }

    // GET /api/batches  OR  /api/batches?warehouseId=2
    @GetMapping("/batches")
    public List<MedicineBatch> getAllBatches(@RequestParam(required = false) Long warehouseId) {
        if (warehouseId != null) {
            return batchRepo.findByWarehouseId(warehouseId);
        }
        return batchRepo.findAll();
    }

    // GET /api/warehouses
    @GetMapping("/warehouses")
    public List<Warehouse> getWarehouses() {
        return warehouseRepo.findAll();
    }

    // GET /api/suppliers
    @GetMapping("/suppliers")
    public List<Supplier> getSuppliers() {
        return supplierRepo.findAll();
    }
}