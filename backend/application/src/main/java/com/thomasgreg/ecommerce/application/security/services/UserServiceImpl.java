package com.thomasgreg.ecommerce.application.security.services;

import com.thomasgreg.ecommerce.application.helpers.PasswordHelper;
import com.thomasgreg.ecommerce.application.security.dtos.request.LoginRequest;
import com.thomasgreg.ecommerce.application.security.dtos.request.UserRequest;
import com.thomasgreg.ecommerce.application.security.dtos.response.LoginResponse;
import com.thomasgreg.ecommerce.application.security.interfaces.services.UserService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.security.entities.Role;
import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.RoleRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.JwtService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtService jwtService;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jwtService = jwtService;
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

        userRepository.add(user);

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

        if (!PasswordHelper.verify(request.password(), user.getPasswordHash())) {
            return ResponseBase.fail("Contraseña incorrecta", 401);
        }

        String token = jwtService.generateToken(user);
        LoginResponse response = new LoginResponse(token, user.getEmail(), user.getUserName(), user.getId());

        return new ResponseBase<>("Inicio de sesión exitoso", 200, response, true);
    }
}