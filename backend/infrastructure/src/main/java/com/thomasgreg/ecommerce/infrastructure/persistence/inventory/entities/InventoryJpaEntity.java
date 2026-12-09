package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.entities.AuditableJpaEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "Inventories", schema = "INVENTORY",
        uniqueConstraints = @UniqueConstraint(name = "UQ_Inventories_ProductId", columnNames = "ProductId"),
        check = {
                @CheckConstraint(name = "CK_Inventories_Quantity", constraint = "Quantity >= 0"),
                @CheckConstraint(name = "CK_Inventories_MinStock", constraint = "MinStock >= 0")})
public class InventoryJpaEntity extends AuditableJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ProductId", nullable = false,
            foreignKey = @ForeignKey(name = "FK_Inventories_Products"))
    private ProductJpaEntity product;

    @Column(name = "Quantity", nullable = false)
    private int quantity;

    @Column(name = "MinStock", nullable = false)
    private int minStock;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public ProductJpaEntity getProduct() {
        return product;
    }

    public void setProduct(ProductJpaEntity product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getMinStock() {
        return minStock;
    }

    public void setMinStock(int minStock) {
        this.minStock = minStock;
    }
}
