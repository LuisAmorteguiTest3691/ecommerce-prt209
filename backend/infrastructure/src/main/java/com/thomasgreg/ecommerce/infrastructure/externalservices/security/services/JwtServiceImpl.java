package com.thomasgreg.ecommerce.infrastructure.externalservices.security.services;

import com.thomasgreg.ecommerce.domain.security.entities.User;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.JwtService;
import com.thomasgreg.ecommerce.infrastructure.externalservices.security.configurations.JwtConfiguration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class JwtServiceImpl implements JwtService {

    private final JwtConfiguration jwtConfiguration;
    private final JwtEncoder jwtEncoder;

    public JwtServiceImpl(JwtConfiguration jwtConfiguration) {
        this.jwtConfiguration = jwtConfiguration;
        SecretKey key = new SecretKeySpec(jwtConfiguration.secretKey().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.jwtEncoder = NimbusJwtEncoder.withSecretKey(key).build();
    }

    @Override
    public String generateToken(User user) {
        Instant now = Instant.now();

        List<String> roles = user.getUserRoles().stream()
                .map(userRole -> userRole.getRole().getCode())
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getEmail())
                .id(UUID.randomUUID().toString())
                .issuer(jwtConfiguration.validIssuer())
                .audience(List.of(jwtConfiguration.validAudience()))
                .issuedAt(now)
                .expiresAt(now.plus(jwtConfiguration.expirationMinutes(), ChronoUnit.MINUTES))
                .claim("userId", user.getId())
                .claim("userName", user.getUserName())
                .claim("roles", roles)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}