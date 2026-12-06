package com.thomasgreg.ecommerce.domain.audit.entities;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;

/**
 * Catálogo fijo AUDIT.AuditActions. Los ids son constantes conocidas por el código.
 */
public class AuditAction extends EntityBase<Short> {

    public static final short INSERT = 1;
    public static final short UPDATE = 2;
    public static final short DELETE = 3;
    public static final short LOGIN = 4;

    private String code;
    private String name;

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
}
