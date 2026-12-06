package com.thomasgreg.ecommerce.infrastructure.persistence.master.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.common.entities.AuditableJpaEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "DocumentTypes", schema = "MASTER",
        uniqueConstraints = @UniqueConstraint(name = "UQ_DocumentTypes_Code", columnNames = "Code"))
public class DocumentTypeJpaEntity extends AuditableJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Code", length = 10, nullable = false)
    private String code;

    @Column(name = "Name", length = 100, nullable = false)
    private String name;

    @Column(name = "IsActive", nullable = false)
    private boolean active = true;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
