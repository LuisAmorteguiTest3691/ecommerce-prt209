package com.thomasgreg.ecommerce.domain.security.entities;

import com.thomasgreg.ecommerce.domain.audit.entities.AuditLog;
import com.thomasgreg.ecommerce.domain.common.entities.AuditableEntity;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class User extends AuditableEntity<Integer> {

    private String userName;
    private String email;
    private String passwordHash;
    private int accessFailedCount;
    private LocalDateTime lockoutEndAt;
    private LocalDateTime lastLoginAt;
    private boolean active = true;

    // ---------- Navegación ----------
    private Customer customer;
    private final List<UserRole> userRoles = new ArrayList<>();
    private List<AuditLog> auditLogs = new ArrayList<>();

    // ---------- Login ----------

    public boolean isLockedOut(LocalDateTime utcNow) {
        return lockoutEndAt != null && lockoutEndAt.isAfter(utcNow);
    }

    public void registerSuccessfulLogin(LocalDateTime utcNow) {
        this.accessFailedCount = 0;
        this.lockoutEndAt = null;
        this.lastLoginAt = utcNow;
    }

    public void registerFailedLogin(LocalDateTime utcNow, int maxAttempts, int lockoutMinutes) {
        this.accessFailedCount++;
        if (this.accessFailedCount >= maxAttempts) {
            this.lockoutEndAt = utcNow.plusMinutes(lockoutMinutes);
            this.accessFailedCount = 0;
        }
    }

    // ---------- Contraseña ----------

    public void changePassword(String newPasswordHash) {
        if (newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new BusinessException("La contraseña no puede estar vacía");
        }
        this.passwordHash = newPasswordHash;
    }

    // ---------- Roles ----------

    public void assignRole(Role role, LocalDateTime utcNow, String assignedBy) {
        if (role == null || !role.isActive()) {
            throw new BusinessException("No se puede asignar un rol inactivo");
        }
        if (hasRole(role.getCode())) {
            throw new BusinessException("El usuario ya tiene el rol " + role.getCode());
        }
        userRoles.add(new UserRole(this, role, utcNow, assignedBy));
    }

    public void removeRole(String roleCode) {
        userRoles.removeIf(ur -> ur.getRole() != null && ur.getRole().getCode().equals(roleCode));
    }

    public boolean hasRole(String roleCode) {
        return userRoles.stream()
                .anyMatch(ur -> ur.getRole() != null && ur.getRole().getCode().equals(roleCode));
    }

    public List<UserRole> getUserRoles() {
        return Collections.unmodifiableList(userRoles);
    }

    // ---------- Estado ----------

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    // ---------- Reconstrucción (usado solo por el mapper de persistencia) ----------

    public void restoreUserRole(UserRole userRole) {
        userRoles.add(userRole);
    }

    public void restoreLoginState(int accessFailedCount, LocalDateTime lockoutEndAt,
                                  LocalDateTime lastLoginAt) {
        this.accessFailedCount = accessFailedCount;
        this.lockoutEndAt = lockoutEndAt;
        this.lastLoginAt = lastLoginAt;
    }

    // ---------- Getters y setters ----------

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

    public LocalDateTime getLockoutEndAt() {
        return lockoutEndAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public boolean isActive() {
        return active;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<AuditLog> getAuditLogs() {
        return auditLogs;
    }

    public void setAuditLogs(List<AuditLog> auditLogs) {
        this.auditLogs = auditLogs;
    }
}
