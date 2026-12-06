package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.common.entities.AuditableJpaEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;

@Entity
@Table(name = "DiscountTypes", schema = "PROMOTIONS",
        uniqueConstraints = @UniqueConstraint(name = "UQ_DiscountTypes_Code", columnNames = "Code"))
@Check(name = "CK_DiscountTypes_Percentage", constraints = "Percentage >= 0 AND Percentage <= 100")
public class DiscountTypeJpaEntity extends AuditableJpaEntity {

    @Id
    @Column(name = "Id", columnDefinition = "tinyint")
    private Short id;

    @Column(name = "Code", length = 30, nullable = false)
    private String code;

    @Column(name = "Name", length = 100, nullable = false)
    private String name;

    @Column(name = "Percentage", precision = 5, scale = 2, nullable = false)
    private BigDecimal percentage;

    @Column(name = "RequiresActivePeriod", nullable = false)
    private boolean requiresActivePeriod;

    @Column(name = "IsActive", nullable = false)
    private boolean active = true;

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

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public boolean isRequiresActivePeriod() {
        return requiresActivePeriod;
    }

    public void setRequiresActivePeriod(boolean requiresActivePeriod) {
        this.requiresActivePeriod = requiresActivePeriod;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
