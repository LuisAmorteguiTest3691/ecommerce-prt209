package com.thomasgreg.ecommerce.domain.audit.entities;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;

import java.util.ArrayList;
import java.util.List;

public class AuditAction extends EntityBase<Short> {

    public static final short INSERT = 1;
    public static final short UPDATE = 2;
    public static final short DELETE = 3;
    public static final short LOGIN = 4;

    private String code;
    private String name;

    private List<AuditLog> auditLogs = new ArrayList<>();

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

    public List<AuditLog> getAuditLogs() {
        return auditLogs;
    }

    public void setAuditLogs(List<AuditLog> auditLogs) {
        this.auditLogs = auditLogs;
    }
}
