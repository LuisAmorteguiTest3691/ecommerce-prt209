package com.thomasgreg.ecommerce.infrastructure.persistence.audit.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "AuditActions", schema = "AUDIT",
        uniqueConstraints = @UniqueConstraint(name = "UQ_AuditActions_Code", columnNames = "Code"))
public class AuditActionJpaEntity {

    @Id
    @Column(name = "Id", columnDefinition = "tinyint")
    private Short id;

    @Column(name = "Code", length = 20, nullable = false)
    private String code;

    @Column(name = "Name", length = 100, nullable = false)
    private String name;

    public Short getId() {
        return id;
    }

    public void setId(Short id) {
        this.id = id;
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
}
