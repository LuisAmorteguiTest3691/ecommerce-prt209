package com.thomasgreg.ecommerce.application.security.services.user;

import com.thomasgreg.ecommerce.application.security.dtos.request.user.UpdateUserRequest;
import com.thomasgreg.ecommerce.application.security.dtos.response.user.UserResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.UpdateUserService;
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

public class UpdateUserServiceImpl implements UpdateUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public UpdateUserServiceImpl(UserRepository userRepository,
                                 RoleRepository roleRepository,
                                 CurrentUserService currentUserService,
                                 AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Override
    public ResponseBase<UserResponse> update(Integer id, UpdateUserRequest request) {
        Optional<User> found = userRepository.getById(id);
        if (found.isEmpty()) {
            return ResponseBase.fail("El usuario no existe", 404);
        }

        User user = found.get();
        String email = request.email().trim();
        String userName = request.userName().trim();

        if (!email.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(email)) {
            return ResponseBase.fail("El correo ya está registrado", 400);
        }

        if (!userName.equalsIgnoreCase(user.getUserName()) && userRepository.existsByUserName(userName)) {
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

        List<String> desiredCodes = roles.stream().map(Role::getCode).toList();
        boolean isCurrentUser = id.equals(currentUserService.getUserId());
        if (isCurrentUser && user.hasRole(Role.ADMIN) && !desiredCodes.contains(Role.ADMIN)) {
            return ResponseBase.fail("No puedes quitarte el rol de administrador", 400);
        }

        user.getUserRoles().stream()
                .map(userRole -> userRole.getRole().getCode())
                .filter(code -> !desiredCodes.contains(code))
                .toList()
                .forEach(user::removeRole);

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        String assignedBy = currentUserService.getUserName();
        roles.stream()
                .filter(role -> !user.hasRole(role.getCode()))
                .forEach(role -> user.assignRole(role, now, assignedBy));

        user.setUserName(userName);
        user.setEmail(email);
        userRepository.update(user);

        UserResponse response = UserResponse.from(user);

        auditService.register(AuditAction.UPDATE, "User", user.getId(), Map.of(
                "userName", response.userName(),
                "email", response.email(),
                "roles", String.join(",", response.roles())));

        return ResponseBase.ok(response, "Usuario actualizado exitosamente");
    }
}
