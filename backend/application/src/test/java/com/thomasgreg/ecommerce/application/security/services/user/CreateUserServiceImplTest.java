package com.thomasgreg.ecommerce.application.security.services.user;

import com.thomasgreg.ecommerce.application.helpers.PasswordHelper;
import com.thomasgreg.ecommerce.application.security.dtos.request.user.CreateUserRequest;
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
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.thomasgreg.ecommerce.application.support.TestData.role;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateUserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private AuditService auditService;

    private CreateUserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CreateUserServiceImpl(userRepository, roleRepository, currentUserService, auditService);
    }

    @Test
    void create_withValidData_savesTheUserWithRolesAndHashedPassword() {
        when(roleRepository.findByCode(Role.ADMIN)).thenReturn(Optional.of(role(1, Role.ADMIN)));
        when(roleRepository.findByCode(Role.CUSTOMER)).thenReturn(Optional.of(role(2, Role.CUSTOMER)));
        when(currentUserService.getUserName()).thenReturn("admin");
        when(userRepository.add(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(9);
            return user;
        });

        ResponseBase<UserResponse> response = service.create(
                new CreateUserRequest(" operador ", "operador@x.com", "Secreta#123", List.of("admin", " customer ")));

        assertThat(response.getStatusCode()).isEqualTo(201);
        assertThat(response.getResponse().userName()).isEqualTo("operador");
        assertThat(response.getResponse().roles()).containsExactly(Role.ADMIN, Role.CUSTOMER);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).add(captor.capture());
        assertThat(PasswordHelper.verify("Secreta#123", captor.getValue().getPasswordHash())).isTrue();
    }

    @Test
    void create_whenEmailIsAlreadyRegistered_returns400() {
        when(userRepository.existsByEmail("operador@x.com")).thenReturn(true);

        ResponseBase<UserResponse> response = service.create(
                new CreateUserRequest("operador", "operador@x.com", "Secreta#123", List.of(Role.ADMIN)));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("El correo ya está registrado");
        verify(userRepository, never()).add(any());
    }

    @Test
    void create_whenRoleDoesNotExist_returns400() {
        when(roleRepository.findByCode("SUPERVISOR")).thenReturn(Optional.empty());

        ResponseBase<UserResponse> response = service.create(
                new CreateUserRequest("operador", "operador@x.com", "Secreta#123", List.of("supervisor")));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("El rol SUPERVISOR no existe o está inactivo");
        verify(userRepository, never()).add(any());
    }
}
