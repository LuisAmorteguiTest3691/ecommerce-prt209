package com.thomasgreg.ecommerce.domain.entities.security;

import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class User extends AuditableEntity<Integer> {

    private String userName;
    private String email;
    private String passwordHash;
    private int accessFailedCount;
    private LocalDateTime lockoutEndAt;
    private LocalDateTime lastLoginAt;
    private boolean active = true;
    private final Set<Role> roles = new HashSet<>();

    public boolean isLockedOut(LocalDateTime now) {
        return lockoutEndAt != null && lockoutEndAt.isAfter(now);
    }

    public void registerSuccessfulLogin(LocalDateTime now) {
        this.accessFailedCount = 0;
        this.lockoutEndAt = null;
        this.lastLoginAt = now;
    }

    public void registerFailedLogin(LocalDateTime now, int maxAttempts, int lockoutMinutes) {
        this.accessFailedCount++;
        if (this.accessFailedCount >= maxAttempts) {
            this.lockoutEndAt = now.plusMinutes(lockoutMinutes);
            this.accessFailedCount = 0;
        }
    }

    public void changePassword(String newPasswordHash) {
        if (newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new BusinessException("La contraseña no puede estar vacía");
        }
        this.passwordHash = newPasswordHash;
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

    public int getAccessFailedCount() {
        return accessFailedCount;
    }

    // Usado solo por el mapper de persistencia para reconstruir el estado.
    // La lógica de negocio debe usar registerSuccessfulLogin / registerFailedLogin.
    public void setAccessFailedCount(int accessFailedCount) {
        this.accessFailedCount = accessFailedCount;
    }

    public LocalDateTime getLockoutEndAt() {
        return lockoutEndAt;
    }

    // Usado solo por el mapper de persistencia.
    public void setLockoutEndAt(LocalDateTime lockoutEndAt) {
        this.lockoutEndAt = lockoutEndAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    // Usado solo por el mapper de persistencia.
    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public boolean isActive() {
        return active;
    }

    public void assignRole(Role role) {
        if (role == null || !role.isActive()) {
            throw new BusinessException("No se puede asignar un rol inactivo");
        }
        roles.add(role);
    }

    public void removeRole(Role role) {
        roles.remove(role);
    }

    public boolean hasRole(String roleCode) {
        return roles.stream().anyMatch(r -> r.getCode().equals(roleCode));
    }

    public Set<Role> getRoles() {
        return Collections.unmodifiableSet(roles);
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

}