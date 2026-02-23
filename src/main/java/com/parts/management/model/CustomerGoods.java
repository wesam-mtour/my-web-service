package com.parts.management.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "customer_goods")
public class CustomerGoods {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    // @GeneratedValue(strategy = GenerationType.IDENTITY)
    // @Column(name = "goods_id")
    // private int goodsId;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "product_number")
    private String productNumber;

    @Column(name = "receiver_name")
    private String receiverName;

    @Column(name = "quantity")
    private int quantity;

    @Column(name = "sale_price")
    private int salePrice;

    @Column(name = "total")
    private int total;

    @Column(name = "note")
    private String note;

    @Column(name = "date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime date;

    public CustomerGoods() {
    }

    public CustomerGoods(String customerId, String productName, String productNumber,
            String receiverName, Integer quantity, Integer salePrice,
            int total, String note, LocalDateTime date) {
        this.customerId = customerId;
        this.productName = productName;
        this.productNumber = productNumber;
        this.receiverName = receiverName;
        this.quantity = quantity;
        this.salePrice = salePrice;
        this.total = total;
        this.note = note;
        this.date = date;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductNumber() {
        return productNumber;
    }

    public void setProductNumber(String productNumber) {
        this.productNumber = productNumber;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(Integer salePrice) {
        this.salePrice = salePrice;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}