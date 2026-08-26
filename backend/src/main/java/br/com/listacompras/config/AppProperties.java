package br.com.listacompras.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(String frontendUrl, boolean oauthEnabled, Jwt jwt, OAuth oauth) {
    public record Jwt(String secret, long accessTokenMinutes, long refreshTokenDays) {}
    public record OAuth(
            String googleClientId,
            String googleClientSecret,
            String facebookClientId,
            String facebookClientSecret
    ) {}
}
