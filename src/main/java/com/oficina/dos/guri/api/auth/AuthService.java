package com.oficina.dos.guri.api.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Usuário ou senha inválidos.";
    private static final String DUMMY_PASSWORD_HASH =
            "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final Duration expiration;

    public AuthService(
            JdbcTemplate jdbcTemplate,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            @Value("${security.jwt.expiration:PT8H}") Duration expiration
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.expiration = expiration;
    }

    public LoginResponse login(LoginRequest request) {
        String login = request == null || request.login() == null ? "" : request.login();
        String senha = request == null || request.senha() == null ? "" : request.senha();
        List<UsuarioCredencial> usuarios = jdbcTemplate.query(
                "SELECT senha_hash, ativo FROM usuario WHERE login = ?",
                (resultSet, rowNumber) -> new UsuarioCredencial(
                        resultSet.getString("senha_hash"),
                        resultSet.getBoolean("ativo")
                ),
                login
        );

        if (usuarios.isEmpty()) {
            passwordEncoder.matches(senha, DUMMY_PASSWORD_HASH);
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }

        UsuarioCredencial usuario = usuarios.getFirst();
        boolean senhaValida = passwordEncoder.matches(senha, usuario.senhaHash());
        if (!usuario.ativo() || !senhaValida) {
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }

        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(expiration);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("servix-api")
                .subject(login)
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
        )).getTokenValue();

        return new LoginResponse(token, expiresAt);
    }

    private record UsuarioCredencial(String senhaHash, boolean ativo) {
    }
}
