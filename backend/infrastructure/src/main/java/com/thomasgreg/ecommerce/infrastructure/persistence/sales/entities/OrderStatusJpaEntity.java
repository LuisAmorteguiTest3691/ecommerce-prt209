package com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "OrderStatuses", schema = "SALES",
        uniqueConstraints = @UniqueConstraint(name = "UQ_OrderStatuses_Code", columnNames = "Code"))
public class OrderStatusJpaEntity {

    @Id
    @Column(name = "Id", columnDefinition = "tinyint")
    private Short id;

    @Column(name = "Code", length = 20, nullable = false)
    private String code;

    @Column(name = "Name", length = 100, nullable = false)
    private String name;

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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
