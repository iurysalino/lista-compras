package br.com.listacompras.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(String frontendUrl, boolean oauthEnabled, Jwt jwt) {
    public record Jwt(String secret, long accessTokenMinutes, long refreshTokenDays) {}
}
