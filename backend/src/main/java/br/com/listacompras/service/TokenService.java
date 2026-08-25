package br.com.listacompras.service;

import br.com.listacompras.config.AppProperties;
import br.com.listacompras.domain.RefreshToken;
import br.com.listacompras.domain.User;
import br.com.listacompras.dto.AuthDtos.TokenResponse;
import br.com.listacompras.dto.UserResponse;
import br.com.listacompras.repository.RefreshTokenRepository;
import br.com.listacompras.security.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
public class TokenService {
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokens;
    private final AppProperties properties;

    public TokenService(JwtService jwtService, RefreshTokenRepository refreshTokens, AppProperties properties) {
        this.jwtService = jwtService;
        this.refreshTokens = refreshTokens;
        this.properties = properties;
    }

    @Transactional
    public TokenResponse issue(User user) {
        String refresh = UUID.randomUUID() + "." + UUID.randomUUID();
        refreshTokens.save(new RefreshToken(user, sha256(refresh), Instant.now().plusSeconds(properties.jwt().refreshTokenDays() * 86400)));
        return new TokenResponse(jwtService.createAccessToken(user), refresh, UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public TokenResponse refresh(String refreshToken) {
        RefreshToken stored = refreshTokens.findByTokenHashAndRevogadoFalse(sha256(refreshToken))
                .filter(token -> token.getExpiraEm().isAfter(Instant.now()))
                .orElseThrow();
        return new TokenResponse(jwtService.createAccessToken(stored.getUser()), refreshToken, UserResponse.from(stored.getUser()));
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
