package com.thomasgreg.ecommerce.domain.security.entities;

import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 7, 10, 0);

    @Test
    void registerFailedLogin_locksTheUserAfterMaxAttempts() {
        User user = new User();

        user.registerFailedLogin(NOW, 3, 15);
        user.registerFailedLogin(NOW, 3, 15);

        assertThat(user.isLockedOut(NOW)).isFalse();

        user.registerFailedLogin(NOW, 3, 15);

        assertThat(user.isLockedOut(NOW)).isTrue();
        assertThat(user.getLockoutEndAt()).isEqualTo(NOW.plusMinutes(15));
        assertThat(user.isLockedOut(NOW.plusMinutes(15))).isFalse();
    }

    @Test
    void registerSuccessfulLogin_resetsFailedAttempts() {
        User user = new User();
        user.registerFailedLogin(NOW, 5, 15);

        user.registerSuccessfulLogin(NOW);

        assertThat(user.getAccessFailedCount()).isZero();
        assertThat(user.getLastLoginAt()).isEqualTo(NOW);
        assertThat(user.getLockoutEndAt()).isNull();
    }

    @Test
    void assignRole_addsTheRole() {
        User user = new User();

        user.assignRole(role(Role.ADMIN), NOW, "admin");

        assertThat(user.hasRole(Role.ADMIN)).isTrue();
    }

    @Test
    void assignRole_whenRoleIsAlreadyAssigned_throwsBusinessException() {
        User user = new User();
        user.assignRole(role(Role.ADMIN), NOW, "admin");

        assertThatThrownBy(() -> user.assignRole(role(Role.ADMIN), NOW, "admin"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void assignRole_whenRoleIsInactive_throwsBusinessException() {
        User user = new User();
        Role role = role(Role.CUSTOMER);
        role.deactivate();

        assertThatThrownBy(() -> user.assignRole(role, NOW, "admin"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("No se puede asignar un rol inactivo");
    }

    @Test
    void removeRole_removesTheRole() {
        User user = new User();
        user.assignRole(role(Role.ADMIN), NOW, "admin");
        user.assignRole(role(Role.CUSTOMER), NOW, "admin");

        user.removeRole(Role.ADMIN);

        assertThat(user.hasRole(Role.ADMIN)).isFalse();
        assertThat(user.hasRole(Role.CUSTOMER)).isTrue();
    }

    @Test
    void changePassword_whenBlank_throwsBusinessException() {
        User user = new User();

        assertThatThrownBy(() -> user.changePassword(" ")).isInstanceOf(BusinessException.class);
    }

    private Role role(String code) {
        Role role = new Role();
        role.setCode(code);
        return role;
    }
}
