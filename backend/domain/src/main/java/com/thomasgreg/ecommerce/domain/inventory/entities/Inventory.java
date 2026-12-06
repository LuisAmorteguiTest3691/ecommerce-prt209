package com.thomasgreg.ecommerce.domain.inventory.entities;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;

public class Inventory extends AuditableEntity<Integer> {

    private Integer productId;
    private int quantity;
    private int minStock;

    // ---------- Navegación ----------
    private Product product;

    // ---------- Movimientos de stock ----------

    public void increase(int amount) {
        validatePositive(amount);
        this.quantity += amount;
    }

    public void decrease(int amount) {
        validatePositive(amount);
        if (!hasStock(amount)) {
            throw new BusinessException("Stock insuficiente para el producto " + productId
                    + ". Disponible: " + quantity + ", solicitado: " + amount);
        }
        this.quantity -= amount;
    }

    public void adjust(int newQuantity) {
        if (newQuantity < 0) {
            throw new BusinessException("El inventario no puede quedar negativo");
        }
        this.quantity = newQuantity;
    }

    // ---------- Consultas ----------

    public boolean hasStock(int amount) {
        return quantity >= amount;
    }

    public boolean isLowStock() {
        return quantity <= minStock;
    }

    // ---------- Reglas internas ----------

    private void validatePositive(int amount) {
        if (amount <= 0) {
            throw new BusinessException("La cantidad debe ser mayor a cero");
        }
    }

    // ---------- Getters y setters ----------

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getMinStock() {
        return minStock;
    }

    public void setMinStock(int minStock) {
        if (minStock < 0) {
            throw new BusinessException("El stock mínimo no puede ser negativo");
        }
        this.minStock = minStock;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
        this.productId = product != null ? product.getId() : null;
    }
}
