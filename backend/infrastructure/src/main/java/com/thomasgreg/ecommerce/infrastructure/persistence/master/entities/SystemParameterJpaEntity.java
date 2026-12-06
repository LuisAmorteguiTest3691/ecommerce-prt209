package com.thomasgreg.ecommerce.infrastructure.persistence.master.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.common.entities.AuditableJpaEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "SystemParameters", schema = "MASTER",
        uniqueConstraints = @UniqueConstraint(name = "UQ_SystemParameters_ParamKey", columnNames = "ParamKey"))
public class SystemParameterJpaEntity extends AuditableJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "ParamKey", length = 60, nullable = false)
    private String paramKey;

    @Column(name = "ParamValue", length = 250, nullable = false)
    private String paramValue;

    @Column(name = "Description", length = 300)
    private String description;

    @Column(name = "IsActive", nullable = false)
    private boolean active = true;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getParamKey() {
        return paramKey;
    }

    public void setParamKey(String paramKey) {
        this.paramKey = paramKey;
    }

    public String getParamValue() {
        return paramValue;
    }

    public void setParamValue(String paramValue) {
        this.paramValue = paramValue;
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

    public void setActive(boolean active) {
        this.active = active;
    }
}
