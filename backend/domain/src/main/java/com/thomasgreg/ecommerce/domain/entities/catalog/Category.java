package com.thomasgreg.ecommerce.domain.entities.catalog;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;

public class Category extends AuditableEntity<Integer> {

    private String code;
    private String name;
    private String description;
    private boolean active = true;

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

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
}