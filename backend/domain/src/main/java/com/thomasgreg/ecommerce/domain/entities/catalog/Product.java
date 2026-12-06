package com.thomasgreg.ecommerce.domain.entities.catalog;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;

import java.math.BigDecimal;

public class Product extends AuditableEntity<Integer> {

    private String sku;
    private Integer categoryId;
    private String name;
    private String description;
    private BigDecimal price;
    private boolean active = true;

    public void changePrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("El precio no puede ser negativo");
        }
        this.price = newPrice;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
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

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }
}
