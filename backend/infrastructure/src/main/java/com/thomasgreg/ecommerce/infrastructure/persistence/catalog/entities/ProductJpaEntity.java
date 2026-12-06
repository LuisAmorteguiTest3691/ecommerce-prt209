package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.common.entities.AuditableJpaEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;

@Entity
@Table(name = "Products", schema = "CATALOG",
        uniqueConstraints = @UniqueConstraint(name = "UQ_Products_Sku", columnNames = "Sku"),
        indexes = {
                @Index(name = "IX_Products_Name", columnList = "Name"),
                @Index(name = "IX_Products_CategoryId_Price", columnList = "CategoryId, Price"),
                @Index(name = "IX_Products_IsActive", columnList = "IsActive")
        })
@Check(name = "CK_Products_Price", constraints = "Price >= 0")
public class ProductJpaEntity extends AuditableJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Sku", length = 30, nullable = false)
    private String sku;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CategoryId", nullable = false,
            foreignKey = @ForeignKey(name = "FK_Products_Categories"))
    private CategoryJpaEntity category;

    @Column(name = "Name", length = 150, nullable = false)
    private String name;

    @Column(name = "Description", length = 500)
    private String description;

    @Column(name = "Price", precision = 18, scale = 2, nullable = false)
    private BigDecimal price;

    @Column(name = "IsActive", nullable = false)
    private boolean active = true;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public CategoryJpaEntity getCategory() {
        return category;
    }

    public void setCategory(CategoryJpaEntity category) {
        this.category = category;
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
