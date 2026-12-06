package com.thomasgreg.ecommerce.domain.sales.entities;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.master.entities.DocumentType;
import com.thomasgreg.ecommerce.domain.security.entities.User;

import java.util.ArrayList;
import java.util.List;

public class Customer extends AuditableEntity<Integer> {

    private Integer userId;
    private Integer documentTypeId;
    private String documentNumber;
    private String firstName;
    private String lastName;
    private String phone;
    private String address;
    private boolean active = true;

    // ---------- Navegación ----------
    private User user;
    private DocumentType documentType;
    private List<Order> orders = new ArrayList<>();

    // ---------- Reglas ----------

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    // ---------- Getters y setters ----------

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getDocumentTypeId() {
        return documentTypeId;
    }

    public void setDocumentTypeId(Integer documentTypeId) {
        this.documentTypeId = documentTypeId;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public boolean isActive() {
        return active;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
        this.documentTypeId = documentType != null ? documentType.getId() : null;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
}
