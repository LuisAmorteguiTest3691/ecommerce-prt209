package com.thomasgreg.ecommerce.application.security.services.user;

import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.DeactivateUserService;
import com.thomasgreg.ecommerce.domain.audit.entities.AuditAction;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.util.Map;
import java.util.Optional;

public class DeactivateUserServiceImpl implements DeactivateUserService {

    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public DeactivateUserServiceImpl(UserRepository userRepository,
                                     CurrentUserService currentUserService,
                                     AuditService auditService) {
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Override
    public ResponseBase<UserResponse> deactivate(Integer id) {
        if (id.equals(currentUserService.getUserId())) {
            return ResponseBase.fail("No puedes desactivar tu propio usuario", 400);
        }

        Optional<User> found = userRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("El usuario no existe", 404);
        }

        User user = found.get();
        user.deactivate();
        userRepository.update(user);

        auditService.register(AuditAction.UPDATE, "User", user.getId(), Map.of("active", user.isActive()));

        return ResponseBase.ok(UserResponse.from(user), "Usuario desactivado exitosamente");
    }
}
