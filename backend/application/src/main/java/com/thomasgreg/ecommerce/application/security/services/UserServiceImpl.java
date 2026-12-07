package com.thomasgreg.ecommerce.application.security.services;

import com.thomasgreg.ecommerce.application.helpers.PasswordHelper;
import com.thomasgreg.ecommerce.application.security.dtos.request.LoginRequest;
import com.thomasgreg.ecommerce.application.security.dtos.request.UserRequest;
import com.thomasgreg.ecommerce.application.security.dtos.response.LoginResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.UserService;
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

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UserServiceImpl implements UserService {

    private static final int DEFAULT_LOGIN_MAX_ATTEMPTS = 5;
    private static final int DEFAULT_LOGIN_LOCKOUT_MINUTES = 15;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtService jwtService;
    private final SystemParameterRepository systemParameterRepository;
    private final AuditService auditService;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           JwtService jwtService,
                           SystemParameterRepository systemParameterRepository,
                           AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jwtService = jwtService;
        this.systemParameterRepository = systemParameterRepository;
        this.auditService = auditService;
    }

    @Override
    public ResponseBase<Boolean> signUp(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            return ResponseBase.fail("El correo ya está registrado", 400);
        }

        if (userRepository.existsByUserName(request.userName())) {
            return ResponseBase.fail("El nombre de usuario ya está registrado", 400);
        }

        if (!request.password().equals(request.passwordConfirm())) {
            return ResponseBase.fail("Las contraseñas no coinciden", 400);
        }

        Optional<Role> customerRole = roleRepository.findByCode(Role.CUSTOMER);
        if (customerRole.isEmpty()) {
            return ResponseBase.fail("El rol CUSTOMER no está configurado", 500);
        }

        User user = new User();
        user.setUserName(request.userName());
        user.setEmail(request.email());
        user.changePassword(PasswordHelper.hashPassword(request.password()));
        user.assignRole(customerRole.get(), LocalDateTime.now(ZoneOffset.UTC), request.userName());

        User saved = userRepository.add(user);

        auditService.register(saved.getId(), AuditAction.INSERT, "User", saved.getId(), Map.of(
                "userName", saved.getUserName(),
                "email", saved.getEmail(),
                "roles", Role.CUSTOMER));

        return new ResponseBase<>("Usuario registrado exitosamente", 201, true, true);
    }

    @Override
    public ResponseBase<LoginResponse> signIn(LoginRequest request) {
        Optional<User> found = userRepository.findByEmail(request.email());
        if (found.isEmpty()) {
            return ResponseBase.fail("Usuario no registrado", 400);
        }

        User user = found.get();
        if (!user.isActive()) {
            return ResponseBase.fail("El usuario está inactivo", 401);
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (user.isLockedOut(now)) {
            return ResponseBase.fail("El usuario está bloqueado temporalmente por intentos fallidos. Intenta más tarde", 401);
        }

        if (!PasswordHelper.verify(request.password(), user.getPasswordHash())) {
            user.registerFailedLogin(now,
                    intParameter(SystemParameter.LOGIN_MAX_ATTEMPTS, DEFAULT_LOGIN_MAX_ATTEMPTS),
                    intParameter(SystemParameter.LOGIN_LOCKOUT_MINUTES, DEFAULT_LOGIN_LOCKOUT_MINUTES));
            userRepository.update(user);
            return ResponseBase.fail("Contraseña incorrecta", 401);
        }

        user.registerSuccessfulLogin(now);
        userRepository.update(user);

        auditService.register(user.getId(), AuditAction.LOGIN, "User", user.getId(), Map.of("email", user.getEmail()));

        List<String> roles = user.getUserRoles().stream()
                .map(userRole -> userRole.getRole().getCode())
                .toList();
        String token = jwtService.generateToken(user);
        LoginResponse response = new LoginResponse(token, user.getEmail(), user.getUserName(), user.getId(), roles);

        return new ResponseBase<>("Inicio de sesión exitoso", 200, response, true);
    }

    private int intParameter(String key, int defaultValue) {
        return systemParameterRepository.findByKey(key)
                .filter(SystemParameter::isActive)
                .map(SystemParameter::asInt)
                .orElse(defaultValue);
    }
}
