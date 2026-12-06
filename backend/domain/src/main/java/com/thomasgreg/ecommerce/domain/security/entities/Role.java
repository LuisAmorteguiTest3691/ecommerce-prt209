package com.thomasgreg.ecommerce.domain.security.entities;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;

import java.util.ArrayList;
import java.util.List;

public class Role extends AuditableEntity<Integer> {

    public static final String ADMIN = "ADMIN";
    public static final String CUSTOMER = "CUSTOMER";

    private String code;
    private String name;
    private String description;
    private boolean active = true;

    // ---------- Navegación ----------
    private List<UserRole> userRoles = new ArrayList<>();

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

    public List<UserRole> getUserRoles() {
        return userRoles;
    }

    public void setUserRoles(List<UserRole> userRoles) {
        this.userRoles = userRoles;
    }
}
