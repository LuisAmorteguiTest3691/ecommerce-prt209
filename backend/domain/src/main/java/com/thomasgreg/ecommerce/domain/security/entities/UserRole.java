package com.thomasgreg.ecommerce.domain.security.entities;

import java.time.LocalDateTime;

/**
 * Tabla intermedia N:M entre User y Role (SECURITY.UserRoles).
 * Llave primaria compuesta: (userId, roleId).
 */
public class UserRole {

    private Integer userId;
    private Integer roleId;
    private LocalDateTime assignedAt;
    private String assignedBy;

    // ---------- Navegación ----------
    private User user;
    private Role role;

    public UserRole() {
    }

    public UserRole(User user, Role role, LocalDateTime assignedAt, String assignedBy) {
        setUser(user);
        setRole(role);
        this.assignedAt = assignedAt;
        this.assignedBy = assignedBy;
    }

    // ---------- Getters y setters ----------

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getRoleId() {
        return roleId;
    }

    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public String getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(String assignedBy) {
        this.assignedBy = assignedBy;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
        this.roleId = role != null ? role.getId() : null;
    }
}
