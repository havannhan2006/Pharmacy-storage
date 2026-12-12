package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "good_receipts_items")
public class GoodReceiptItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "receipt_id", nullable = false)
    private GoodReceipt receipt;

    @ManyToOne
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @Column(name = "lot_number", nullable = false)
    private String lotNumber;

    @Column(name = "actual_qty", nullable = false)
    private Integer actualQty;

    @Column(name = "import_price")
    private BigDecimal importPrice;

    @Column(name = "vat_price")
    private BigDecimal vatPrice;

    @Column(name = "line_total")
    private BigDecimal lineTotal;

    @Column(name = "bhyt_price")
    private BigDecimal bhytPrice;

    @Column(name = "profit_margin_percent")
    private BigDecimal profitMarginPercent;

    @Column(name = "selling_price")
    private BigDecimal sellingPrice;

    public GoodReceiptItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public GoodReceipt getReceipt() { return receipt; }
    public void setReceipt(GoodReceipt receipt) { this.receipt = receipt; }
    public Medicine getMedicine() { return medicine; }
    public void setMedicine(Medicine medicine) { this.medicine = medicine; }
    public String getLotNumber() { return lotNumber; }
    public void setLotNumber(String lotNumber) { this.lotNumber = lotNumber; }
    public Integer getActualQty() { return actualQty; }
    public void setActualQty(Integer actualQty) { this.actualQty = actualQty; }
    public BigDecimal getImportPrice() { return importPrice; }
    public void setImportPrice(BigDecimal importPrice) { this.importPrice = importPrice; }
    public BigDecimal getVatPrice() { return vatPrice; }
    public void setVatPrice(BigDecimal vatPrice) { this.vatPrice = vatPrice; }
    public BigDecimal getLineTotal() { return lineTotal; }
    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
    public BigDecimal getBhytPrice() { return bhytPrice; }
    public void setBhytPrice(BigDecimal bhytPrice) { this.bhytPrice = bhytPrice; }
    public BigDecimal getProfitMarginPercent() { return profitMarginPercent; }
    public void setProfitMarginPercent(BigDecimal profitMarginPercent) { this.profitMarginPercent = profitMarginPercent; }
    public BigDecimal getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(BigDecimal sellingPrice) { this.sellingPrice = sellingPrice; }
}