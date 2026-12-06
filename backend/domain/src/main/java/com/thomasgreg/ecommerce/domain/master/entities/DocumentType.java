package com.thomasgreg.ecommerce.domain.master.entities;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;

import java.util.ArrayList;
import java.util.List;

public class DocumentType extends AuditableEntity<Integer> {

    private String code;
    private String name;
    private boolean active = true;

    // ---------- Navegación ----------
    private List<Customer> customers = new ArrayList<>();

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

    public boolean isActive() {
        return active;
    }

    public List<Customer> getCustomers() {
        return customers;
    }

    public void setCustomers(List<Customer> customers) {
        this.customers = customers;
    }
}
