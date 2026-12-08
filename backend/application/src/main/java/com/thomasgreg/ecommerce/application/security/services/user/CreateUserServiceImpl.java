package com.thomasgreg.ecommerce.application.security.services.user;

import com.thomasgreg.ecommerce.application.helpers.PasswordHelper;
import com.thomasgreg.ecommerce.application.security.dtos.request.user.CreateUserRequest;
import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.CreateUserService;
import com.thomasgreg.ecommerce.domain.audit.entities.AuditAction;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.security.entities.Role;
import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.RoleRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class CreateUserServiceImpl implements CreateUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public CreateUserServiceImpl(UserRepository userRepository,
                                 RoleRepository roleRepository,
                                 CurrentUserService currentUserService,
                                 AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Override
    public ResponseBase<UserResponse> create(CreateUserRequest request) {
        String email = request.email().trim();
        String userName = request.userName().trim();

        if (userRepository.existsByEmail(email)) {
            return ResponseBase.fail("El correo ya está registrado", 400);
        }

        if (userRepository.existsByUserName(userName)) {
            return ResponseBase.fail("El nombre de usuario ya está registrado", 400);
        }

        List<Role> roles = new ArrayList<>();
        for (String code : request.roles().stream().map(role -> role.trim().toUpperCase(Locale.ROOT)).distinct().toList()) {
            Optional<Role> role = roleRepository.findByCode(code);
            if (role.isEmpty() || !role.get().isActive()) {
                return ResponseBase.fail("El rol " + code + " no existe o está inactivo", 400);
            }
            roles.add(role.get());
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        String assignedBy = currentUserService.getUserName();

        User user = new User();
        user.setUserName(userName);
        user.setEmail(email);
        user.changePassword(PasswordHelper.hashPassword(request.password()));
        roles.forEach(role -> user.assignRole(role, now, assignedBy));

        User saved = userRepository.add(user);
        UserResponse response = UserResponse.from(saved);

        auditService.register(AuditAction.INSERT, "User", saved.getId(), Map.of(
                "userName", response.userName(),
                "email", response.email(),
                "roles", String.join(",", response.roles())));

        return new ResponseBase<>("Usuario creado exitosamente", 201, response, true);
    }
}
