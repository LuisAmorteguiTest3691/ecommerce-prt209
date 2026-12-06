package com.thomasgreg.ecommerce.infrastructure.persistence.security.entities;

import com.thomasgreg.ecommerce.infrastructure.persistence.common.entities.AuditableJpaEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Users", schema = "SECURITY",
        uniqueConstraints = {
                @UniqueConstraint(name = "UQ_Users_UserName", columnNames = "UserName"),
                @UniqueConstraint(name = "UQ_Users_Email", columnNames = "Email")
        })
public class UserJpaEntity extends AuditableJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "UserName", length = 50, nullable = false)
    private String userName;

    @Column(name = "Email", length = 150, nullable = false)
    private String email;

    @Column(name = "PasswordHash", length = 500, nullable = false)
    private String passwordHash;

    @Column(name = "AccessFailedCount", nullable = false)
    private int accessFailedCount;

    @Column(name = "LockoutEndAt")
    private LocalDateTime lockoutEndAt;

    @Column(name = "LastLoginAt")
    private LocalDateTime lastLoginAt;

    @Column(name = "IsActive", nullable = false)
    private boolean active = true;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public int getAccessFailedCount() {
        return accessFailedCount;
    }

    public void setAccessFailedCount(int accessFailedCount) {
        this.accessFailedCount = accessFailedCount;
    }

    public LocalDateTime getLockoutEndAt() {
        return lockoutEndAt;
    }

    public void setLockoutEndAt(LocalDateTime lockoutEndAt) {
        this.lockoutEndAt = lockoutEndAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
