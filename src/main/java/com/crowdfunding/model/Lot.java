package com.crowdfunding.model;

import java.math.BigDecimal;

/**
 * POJO-модель таблицы crowdfunding.lots
 */
public class Lot {
    private int lotId;
    private int projectId;
    private String title;
    private String description;
    private String lotType;
    private BigDecimal price;
    private Integer quantity;  // может быть null

    public Lot(int projectId, String title, String description,
               String lotType, BigDecimal price, Integer quantity) {
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.lotType = lotType;
        this.price = price;
        this.quantity = quantity;
    }

    public Lot(int lotId, int projectId, String title, String description,
               String lotType, BigDecimal price, Integer quantity) {
        this.lotId = lotId;
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.lotType = lotType;
        this.price = price;
        this.quantity = quantity;
    }

    public int getLotId()                        { return lotId; }
    public void setLotId(int lotId)              { this.lotId = lotId; }
    public int getProjectId()                    { return projectId; }
    public void setProjectId(int projectId)      { this.projectId = projectId; }
    public String getTitle()                     { return title; }
    public void setTitle(String title)           { this.title = title; }
    public String getDescription()               { return description; }
    public void setDescription(String d)         { this.description = d; }
    public String getLotType()                   { return lotType; }
    public void setLotType(String lotType)       { this.lotType = lotType; }
    public BigDecimal getPrice()                 { return price; }
    public void setPrice(BigDecimal price)       { this.price = price; }
    public Integer getQuantity()                 { return quantity; }
    public void setQuantity(Integer quantity)    { this.quantity = quantity; }

    @Override
    public String toString() {
        return String.format("Lot{id=%d, projectId=%d, title='%s', type='%s', price=%s, qty=%s}",
                lotId, projectId, title, lotType, price, quantity);
    }
}
