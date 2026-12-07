package com.thomasgreg.ecommerce.application.security.services.user;

import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeactivateUserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private AuditService auditService;

    private DeactivateUserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DeactivateUserServiceImpl(userRepository, currentUserService, auditService);
    }

    @Test
    void deactivate_anotherUser_deactivatesIt() {
        User user = new User();
        user.setId(7);
        when(currentUserService.getUserId()).thenReturn(2);
        when(userRepository.getById(7)).thenReturn(Optional.of(user));

        ResponseBase<UserResponse> response = service.deactivate(7);

        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(user.isActive()).isFalse();
        verify(userRepository).update(user);
    }

    @Test
    void deactivate_yourself_returns400() {
        when(currentUserService.getUserId()).thenReturn(2);

        ResponseBase<UserResponse> response = service.deactivate(2);

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("No puedes desactivar tu propio usuario");
        verifyNoInteractions(userRepository);
    }
}
