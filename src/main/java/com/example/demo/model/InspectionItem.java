package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "inspection_items")
public class InspectionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "report_id", nullable = false)
    private InspectionReport report;

    @ManyToOne
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @Column(name = "lot_number", nullable = false)
    private String lotNumber;

    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    @Column(name = "import_date", nullable = false)
    private LocalDate importDate;

    @Column(name = "received_qty", nullable = false)
    private Integer receivedQty;

    @Column(name = "missing_qty")
    private Integer missingQty = 0;

    @Column(name = "returned_qty")
    private Integer returnedQty = 0;

    @Column(name = "return_reason")
    private String returnReason;

    @Column(name = "vat_price")
    private BigDecimal vatPrice;

    @Column(name = "sensory_check")
    private String sensoryCheck;

    @Column(name = "storage_temp")
    private String storageTemp;

    public InspectionItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public InspectionReport getReport() { return report; }
    public void setReport(InspectionReport report) { this.report = report; }
    public Medicine getMedicine() { return medicine; }
    public void setMedicine(Medicine medicine) { this.medicine = medicine; }
    public String getLotNumber() { return lotNumber; }
    public void setLotNumber(String lotNumber) { this.lotNumber = lotNumber; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }
    public LocalDate getImportDate() { return importDate; }
    public void setImportDate(LocalDate importDate) { this.importDate = importDate; }
    public Integer getReceivedQty() { return receivedQty; }
    public void setReceivedQty(Integer receivedQty) { this.receivedQty = receivedQty; }
    public Integer getMissingQty() { return missingQty; }
    public void setMissingQty(Integer missingQty) { this.missingQty = missingQty; }
    public Integer getReturnedQty() { return returnedQty; }
    public void setReturnedQty(Integer returnedQty) { this.returnedQty = returnedQty; }
    public String getReturnReason() { return returnReason; }
    public void setReturnReason(String returnReason) { this.returnReason = returnReason; }
    public BigDecimal getVatPrice() { return vatPrice; }
    public void setVatPrice(BigDecimal vatPrice) { this.vatPrice = vatPrice; }
    public String getSensoryCheck() { return sensoryCheck; }
    public void setSensoryCheck(String sensoryCheck) { this.sensoryCheck = sensoryCheck; }
    public String getStorageTemp() { return storageTemp; }
    public void setStorageTemp(String storageTemp) { this.storageTemp = storageTemp; }
}