package com.example.demo.service;

import com.example.demo.controller.ReceivingController.ReceiptDTO;
import com.example.demo.controller.ReceivingController.ReceiptItemDTO;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class ReceivingService {

    private final GoodReceiptRepository receiptRepo;
    private final InspectionReportRepository inspectionRepo;
    private final WarehouseRepository warehouseRepo;
    private final SupplierRepository supplierRepo;
    private final MedicineRepository medicineRepo;
    private final MedicineBatchRepository batchRepo;

    public ReceivingService(
            GoodReceiptRepository receiptRepo,
            InspectionReportRepository inspectionRepo,
            WarehouseRepository warehouseRepo,
            SupplierRepository supplierRepo,
            MedicineRepository medicineRepo,
            MedicineBatchRepository batchRepo) {
        this.receiptRepo = receiptRepo;
        this.inspectionRepo = inspectionRepo;
        this.warehouseRepo = warehouseRepo;
        this.supplierRepo = supplierRepo;
        this.medicineRepo = medicineRepo;
        this.batchRepo = batchRepo;
    }

    @Transactional
    public GoodReceipt saveReceiptAndUpdateStock(ReceiptDTO dto) {
        InspectionReport inspection = inspectionRepo.findById(dto.inspectionId()).orElseThrow();
        Warehouse warehouse = warehouseRepo.findById(dto.warehouseId()).orElseThrow();
        Supplier supplier = supplierRepo.findById(dto.supplierId()).orElseThrow();

        GoodReceipt receipt = new GoodReceipt();
        receipt.setReceiptNo(dto.receiptNo());
        receipt.setInspection(inspection);
        receipt.setWarehouse(warehouse);
        receipt.setSupplier(supplier);
        receipt.setReceiptDate(dto.receiptDate() != null ? dto.receiptDate() : LocalDate.now());
        receipt.setInvoiceNo(dto.invoiceNo());
        receipt.setInvoiceDate(dto.invoiceDate());
        receipt.setAccountingCode(dto.accountingCode());
        receipt.setVatRate(dto.vatRate());
        receipt.setSignatories(dto.signatories());

        BigDecimal grandTotal = BigDecimal.ZERO;

        if (dto.items() != null) {
            for (ReceiptItemDTO itemDto : dto.items()) {
                Medicine medicine = medicineRepo.findById(itemDto.medicineId()).orElseThrow();

                BigDecimal vatPrice = itemDto.vatPrice() != null ? itemDto.vatPrice() : BigDecimal.ZERO;
                BigDecimal lineTotal = itemDto.lineTotal() != null
                        ? itemDto.lineTotal()
                        : vatPrice.multiply(BigDecimal.valueOf(itemDto.actualQty()));

                GoodReceiptItem item = new GoodReceiptItem();
                item.setReceipt(receipt);
                item.setMedicine(medicine);
                item.setLotNumber(itemDto.lotNumber());
                item.setActualQty(itemDto.actualQty());
                item.setImportPrice(itemDto.importPrice());
                item.setVatPrice(vatPrice);
                item.setLineTotal(lineTotal);
                item.setBhytPrice(itemDto.bhytPrice());
                item.setProfitMarginPercent(itemDto.profitMarginPercent());
                item.setSellingPrice(itemDto.sellingPrice());
                receipt.getItems().add(item);

                grandTotal = grandTotal.add(lineTotal);

                // Sync stock into medicine_batches
                LocalDate expDate = inspection.getItems().stream()
                        .filter(i -> i.getMedicine().getId().equals(medicine.getId())
                                && i.getLotNumber().equals(itemDto.lotNumber()))
                        .map(InspectionItem::getExpirationDate)
                        .findFirst()
                        .orElse(receipt.getReceiptDate().plusYears(2));

                MedicineBatch batch = batchRepo
                        .findByMedicineIdAndWarehouseIdAndLotNumber(
                                medicine.getId(), warehouse.getId(), itemDto.lotNumber())
                        .orElseGet(() -> {
                            MedicineBatch b = new MedicineBatch();
                            b.setMedicine(medicine);
                            b.setWarehouse(warehouse);
                            b.setSupplier(supplier);
                            b.setLotNumber(itemDto.lotNumber());
                            b.setExpirationDate(expDate);
                            b.setImportDate(receipt.getReceiptDate());
                            b.setQuantity(0);
                            return b;
                        });

                batch.setQuantity(batch.getQuantity() + itemDto.actualQty());
                batch.setImportPrice(itemDto.importPrice() != null ? itemDto.importPrice() : vatPrice);
                batch.setSellingPrice(itemDto.sellingPrice() != null ? itemDto.sellingPrice() : vatPrice);
                batchRepo.save(batch);
            }
        }

        receipt.setTotalAmount(dto.totalAmount() != null ? dto.totalAmount() : grandTotal);
        return receiptRepo.save(receipt);
    }
}
