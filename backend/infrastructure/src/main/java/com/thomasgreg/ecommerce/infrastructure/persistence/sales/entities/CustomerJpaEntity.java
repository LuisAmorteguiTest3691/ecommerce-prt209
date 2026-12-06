package com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.common.entities.AuditableJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.DocumentTypeJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserJpaEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "Customers", schema = "SALES",
        uniqueConstraints = {
                @UniqueConstraint(name = "UQ_Customers_UserId", columnNames = "UserId"),
                @UniqueConstraint(name = "UQ_Customers_Document", columnNames = {"DocumentTypeId", "DocumentNumber"})
        })
public class CustomerJpaEntity extends AuditableJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "UserId", nullable = false,
            foreignKey = @ForeignKey(name = "FK_Customers_Users"))
    private UserJpaEntity user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "DocumentTypeId", nullable = false,
            foreignKey = @ForeignKey(name = "FK_Customers_DocumentTypes"))
    private DocumentTypeJpaEntity documentType;

    @Column(name = "DocumentNumber", length = 20, nullable = false)
    private String documentNumber;

    @Column(name = "FirstName", length = 100, nullable = false)
    private String firstName;

    @Column(name = "LastName", length = 100, nullable = false)
    private String lastName;

    @Column(name = "Phone", length = 20)
    private String phone;

    @Column(name = "Address", length = 250)
    private String address;

    @Column(name = "IsActive", nullable = false)
    private boolean active = true;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public UserJpaEntity getUser() {
        return user;
    }

    public void setUser(UserJpaEntity user) {
        this.user = user;
    }

    public DocumentTypeJpaEntity getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentTypeJpaEntity documentType) {
        this.documentType = documentType;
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

    public void setActive(boolean active) {
        this.active = active;
    }
}
