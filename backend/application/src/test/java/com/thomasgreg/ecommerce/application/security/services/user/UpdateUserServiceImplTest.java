package com.thomasgreg.ecommerce.application.security.services.user;

import com.thomasgreg.ecommerce.application.security.dtos.request.user.UpdateUserRequest;
import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.security.entities.Role;
import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.RoleRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static com.thomasgreg.ecommerce.application.support.TestData.role;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateUserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private AuditService auditService;

    private UpdateUserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UpdateUserServiceImpl(userRepository, roleRepository, currentUserService, auditService);
    }

    @Test
    void update_replacesTheRolesOfAnotherUser() {
        User user = user(7, "cliente", "cliente@x.com", Role.CUSTOMER);
        when(userRepository.getById(7)).thenReturn(Optional.of(user));
        when(roleRepository.findByCode(Role.ADMIN)).thenReturn(Optional.of(role(1, Role.ADMIN)));
        when(currentUserService.getUserId()).thenReturn(2);
        when(currentUserService.getUserName()).thenReturn("admin");

        ResponseBase<UserResponse> response = service.update(7,
                new UpdateUserRequest("cliente", "cliente@x.com", List.of(Role.ADMIN)));

        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(user.hasRole(Role.ADMIN)).isTrue();
        assertThat(user.hasRole(Role.CUSTOMER)).isFalse();
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository).update(user);
    }

    @Test
    void update_whenAdminRemovesTheirOwnAdminRole_returns400() {
        User user = user(2, "admin", "admin@x.com", Role.ADMIN);
        when(userRepository.getById(2)).thenReturn(Optional.of(user));
        when(roleRepository.findByCode(Role.CUSTOMER)).thenReturn(Optional.of(role(2, Role.CUSTOMER)));
        when(currentUserService.getUserId()).thenReturn(2);

        ResponseBase<UserResponse> response = service.update(2,
                new UpdateUserRequest("admin", "admin@x.com", List.of(Role.CUSTOMER)));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("No puedes quitarte el rol de administrador");
        assertThat(user.hasRole(Role.ADMIN)).isTrue();
        verify(userRepository, never()).update(any());
    }

    @Test
    void update_whenNewEmailBelongsToAnotherUser_returns400() {
        when(userRepository.getById(7)).thenReturn(Optional.of(user(7, "cliente", "cliente@x.com", Role.CUSTOMER)));
        when(userRepository.existsByEmail("otro@x.com")).thenReturn(true);

        ResponseBase<UserResponse> response = service.update(7,
                new UpdateUserRequest("cliente", "otro@x.com", List.of(Role.CUSTOMER)));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("El correo ya está registrado");
    }

    @Test
    void update_whenUserDoesNotExist_returns404() {
        when(userRepository.getById(7)).thenReturn(Optional.empty());

        ResponseBase<UserResponse> response = service.update(7,
                new UpdateUserRequest("cliente", "cliente@x.com", List.of(Role.CUSTOMER)));

        assertThat(response.getStatusCode()).isEqualTo(404);
    }

    private User user(Integer id, String userName, String email, String roleCode) {
        User user = new User();
        user.setId(id);
        user.setUserName(userName);
        user.setEmail(email);
        user.assignRole(role(Role.ADMIN.equals(roleCode) ? 1 : 2, roleCode), LocalDateTime.now(), "system");
        return user;
    }
}
