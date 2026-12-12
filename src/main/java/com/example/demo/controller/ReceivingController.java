package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.ReceivingService;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ReceivingController {

    private final InspectionReportRepository inspectionRepo;
    private final GoodReceiptRepository receiptRepo;
    private final PurchaseRequestRepository requestRepo;
    private final WarehouseRepository warehouseRepo;
    private final MedicineRepository medicineRepo;
    private final ReceivingService receivingService;

    public ReceivingController(
            InspectionReportRepository inspectionRepo,
            GoodReceiptRepository receiptRepo,
            PurchaseRequestRepository requestRepo,
            WarehouseRepository warehouseRepo,
            MedicineRepository medicineRepo,
            ReceivingService receivingService) {
        this.inspectionRepo = inspectionRepo;
        this.receiptRepo = receiptRepo;
        this.requestRepo = requestRepo;
        this.warehouseRepo = warehouseRepo;
        this.medicineRepo = medicineRepo;
        this.receivingService = receivingService;
    }

    public record InspectionItemDTO(
            Long medicineId, String lotNumber, LocalDate expirationDate, LocalDate importDate,
            Integer receivedQty, Integer missingQty, Integer returnedQty, String returnReason,
            BigDecimal vatPrice, String sensoryCheck, String storageTemp) {}

    public record InspectionDTO(
            String reportCode, Long requestId, Long warehouseId,
            LocalDate fromDate, LocalDate toDate, String inspector, List<InspectionItemDTO> items) {}

    public record ReceiptItemDTO(
            Long medicineId, String lotNumber, Integer actualQty,
            BigDecimal importPrice, BigDecimal vatPrice, BigDecimal lineTotal,
            BigDecimal bhytPrice, BigDecimal profitMarginPercent, BigDecimal sellingPrice) {}

    public record ReceiptDTO(
            String receiptNo, Long inspectionId, Long warehouseId, Long supplierId,
            LocalDate receiptDate, String invoiceNo, LocalDate invoiceDate,
            String accountingCode, BigDecimal vatRate, BigDecimal totalAmount,
            String signatories, List<ReceiptItemDTO> items) {}

    @GetMapping("/inspections")
    public List<InspectionReport> getInspections() {
        return inspectionRepo.findAll();
    }

    @PostMapping("/inspections")
    public InspectionReport createInspection(@RequestBody InspectionDTO dto) {
        InspectionReport report = new InspectionReport();
        report.setReportCode(dto.reportCode());
        report.setRequest(requestRepo.findById(dto.requestId()).orElseThrow());
        report.setWarehouse(warehouseRepo.findById(dto.warehouseId()).orElseThrow());
        report.setFromDate(dto.fromDate() != null ? dto.fromDate() : LocalDate.now());
        report.setToDate(dto.toDate() != null ? dto.toDate() : LocalDate.now());
        report.setInspector(dto.inspector());

        if (dto.items() != null) {
            for (InspectionItemDTO itemDto : dto.items()) {
                InspectionItem item = new InspectionItem();
                item.setReport(report);
                item.setMedicine(medicineRepo.findById(itemDto.medicineId()).orElseThrow());
                item.setLotNumber(itemDto.lotNumber());
                item.setExpirationDate(itemDto.expirationDate());
                item.setImportDate(itemDto.importDate() != null ? itemDto.importDate() : LocalDate.now());
                item.setReceivedQty(itemDto.receivedQty());
                item.setMissingQty(itemDto.missingQty() != null ? itemDto.missingQty() : 0);
                item.setReturnedQty(itemDto.returnedQty() != null ? itemDto.returnedQty() : 0);
                item.setReturnReason(itemDto.returnReason());
                item.setVatPrice(itemDto.vatPrice());
                item.setSensoryCheck(itemDto.sensoryCheck());
                item.setStorageTemp(itemDto.storageTemp());
                report.getItems().add(item);
            }
        }
        return inspectionRepo.save(report);
    }

    @GetMapping("/receipts")
    public List<GoodReceipt> getReceipts() {
        return receiptRepo.findAll();
    }

    @PostMapping("/receipts")
    public GoodReceipt createReceipt(@RequestBody ReceiptDTO dto) {
        return receivingService.saveReceiptAndUpdateStock(dto);
    }
}