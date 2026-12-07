package com.thomasgreg.ecommerce.application.security.services;

import com.thomasgreg.ecommerce.application.helpers.PasswordHelper;
import com.thomasgreg.ecommerce.application.security.dtos.request.LoginRequest;
import com.thomasgreg.ecommerce.application.security.dtos.request.UserRequest;
import com.thomasgreg.ecommerce.application.security.dtos.response.LoginResponse;
import com.thomasgreg.ecommerce.domain.audit.entities.AuditAction;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.master.entities.SystemParameter;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.SystemParameterRepository;
import com.thomasgreg.ecommerce.domain.security.entities.Role;
import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.RoleRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static com.thomasgreg.ecommerce.application.support.TestData.role;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final String EMAIL = "admin@ecommerce.com";
    private static final String PASSWORD = "Secreta#123";

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private SystemParameterRepository systemParameterRepository;

    @Mock
    private AuditService auditService;

    private UserServiceImpl service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl(userRepository, roleRepository, jwtService, systemParameterRepository,
                auditService);
        user = new User();
        user.setId(2);
        user.setUserName("admin");
        user.setEmail(EMAIL);
        user.changePassword(PasswordHelper.hashPassword(PASSWORD));
        user.assignRole(role(1, Role.ADMIN), LocalDateTime.now(), "system");
    }

    @Test
    void signIn_withValidCredentials_returnsTokenAndRoles() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        ResponseBase<LoginResponse> response = service.signIn(new LoginRequest(EMAIL, PASSWORD));

        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(response.getResponse().token()).isEqualTo("jwt-token");
        assertThat(response.getResponse().roles()).containsExactly(Role.ADMIN);
        assertThat(user.getLastLoginAt()).isNotNull();
        verify(userRepository).update(user);
        verify(auditService).register(eq(2), eq(AuditAction.LOGIN), eq("User"), eq(2), anyMap());
    }

    @Test
    void signIn_withWrongPassword_registersTheFailedAttempt() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        givenLoginParameters("5", "15");

        ResponseBase<LoginResponse> response = service.signIn(new LoginRequest(EMAIL, "Incorrecta#1"));

        assertThat(response.getStatusCode()).isEqualTo(401);
        assertThat(response.getMessage()).isEqualTo("Contraseña incorrecta");
        assertThat(user.getAccessFailedCount()).isEqualTo(1);
        verify(userRepository).update(user);
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void signIn_afterMaxFailedAttempts_locksTheUser() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        givenLoginParameters("3", "15");

        service.signIn(new LoginRequest(EMAIL, "Incorrecta#1"));
        service.signIn(new LoginRequest(EMAIL, "Incorrecta#1"));
        service.signIn(new LoginRequest(EMAIL, "Incorrecta#1"));
        ResponseBase<LoginResponse> response = service.signIn(new LoginRequest(EMAIL, PASSWORD));

        assertThat(response.getStatusCode()).isEqualTo(401);
        assertThat(response.getMessage()).startsWith("El usuario está bloqueado temporalmente");
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void signIn_whenUserIsInactive_returns401() {
        user.deactivate();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        ResponseBase<LoginResponse> response = service.signIn(new LoginRequest(EMAIL, PASSWORD));

        assertThat(response.getStatusCode()).isEqualTo(401);
        assertThat(response.getMessage()).isEqualTo("El usuario está inactivo");
    }

    @Test
    void signIn_whenEmailIsNotRegistered_returns400() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        ResponseBase<LoginResponse> response = service.signIn(new LoginRequest(EMAIL, PASSWORD));

        assertThat(response.getStatusCode()).isEqualTo(400);
    }

    @Test
    void signUp_whenEmailIsAlreadyRegistered_returns400() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

        ResponseBase<Boolean> response = service.signUp(new UserRequest("nuevo", EMAIL, PASSWORD, PASSWORD));

        assertThat(response.getStatusCode()).isEqualTo(400);
        verify(userRepository, never()).add(any());
    }

    @Test
    void signUp_assignsTheCustomerRoleAndHashesThePassword() {
        when(roleRepository.findByCode(Role.CUSTOMER)).thenReturn(Optional.of(role(2, Role.CUSTOMER)));
        when(userRepository.add(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(8);
            return saved;
        });

        ResponseBase<Boolean> response = service.signUp(new UserRequest("nuevo", "nuevo@x.com", PASSWORD, PASSWORD));

        assertThat(response.getStatusCode()).isEqualTo(201);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).add(captor.capture());
        assertThat(captor.getValue().hasRole(Role.CUSTOMER)).isTrue();
        assertThat(captor.getValue().getPasswordHash()).isNotEqualTo(PASSWORD);
        assertThat(PasswordHelper.verify(PASSWORD, captor.getValue().getPasswordHash())).isTrue();
    }

    private void givenLoginParameters(String maxAttempts, String lockoutMinutes) {
        when(systemParameterRepository.findByKey(SystemParameter.LOGIN_MAX_ATTEMPTS))
                .thenReturn(Optional.of(parameter(SystemParameter.LOGIN_MAX_ATTEMPTS, maxAttempts)));
        when(systemParameterRepository.findByKey(SystemParameter.LOGIN_LOCKOUT_MINUTES))
                .thenReturn(Optional.of(parameter(SystemParameter.LOGIN_LOCKOUT_MINUTES, lockoutMinutes)));
    }

    private SystemParameter parameter(String key, String value) {
        SystemParameter parameter = new SystemParameter();
        parameter.setParamKey(key);
        parameter.changeValue(value);
        return parameter;
    }
}
