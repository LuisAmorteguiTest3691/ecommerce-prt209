package com.thomasgreg.ecommerce.domain.entities.master;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;

public class DocumentType extends AuditableEntity<Integer> {

    private String code;
    private String name;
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

    public boolean isActive() {
        return active;
    }
}