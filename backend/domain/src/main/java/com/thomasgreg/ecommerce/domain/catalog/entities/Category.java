package com.thomasgreg.ecommerce.domain.catalog.entities;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;

import java.util.ArrayList;
import java.util.List;

public class Category extends AuditableEntity<Integer> {

    private String code;
    private String name;
    private String description;
    private boolean active = true;

    // ---------- Navegación ----------
    private List<Product> products = new ArrayList<>();

    // ---------- Reglas ----------

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    // ---------- Getters y setters ----------

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public boolean isActive() {
        return active;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }
}
