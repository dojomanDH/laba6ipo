package com.sto.models;

import java.math.BigDecimal;

/**
 * Модель запчасти/детали для СТО
 */
public class Part {
    private Long id;
    private String name;
    private String description;
    private String partNumber;
    private BigDecimal price;
    private Integer stockQuantity;
    private String manufacturer;

    public Part() {
    }

    public Part(Long id, String name, String description, String partNumber, 
                BigDecimal price, Integer stockQuantity, String manufacturer) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.partNumber = partNumber;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.manufacturer = manufacturer;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPartNumber() {
        return partNumber;
    }

    public void setPartNumber(String partNumber) {
        this.partNumber = partNumber;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }
}

