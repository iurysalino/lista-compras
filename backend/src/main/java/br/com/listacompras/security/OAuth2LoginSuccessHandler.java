package br.com.listacompras.security;

import br.com.listacompras.config.AppProperties;
import br.com.listacompras.domain.AuthProvider;
import br.com.listacompras.dto.AuthDtos.TokenResponse;
import br.com.listacompras.service.TokenService;
import br.com.listacompras.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {
    private final UserService userService;
    private final TokenService tokenService;
    private final AppProperties properties;

    public OAuth2LoginSuccessHandler(UserService userService, TokenService tokenService, AppProperties properties) {
        this.userService = userService;
        this.tokenService = tokenService;
        this.properties = properties;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String registration = request.getRequestURI().contains("facebook") ? "facebook" : "google";
        String email = oauthUser.getAttribute("email");
        String name = firstNonNull(oauthUser.getAttribute("name"), "Usuario");
        String picture = firstNonNull(oauthUser.getAttribute("picture"), null);
        String providerId = firstNonNull(oauthUser.getName(), email);
        AuthProvider provider = "facebook".equals(registration) ? AuthProvider.FACEBOOK : AuthProvider.GOOGLE;

        TokenResponse tokens = tokenService.issue(userService.upsertOAuthUser(name, email, picture, provider, providerId));
        String redirect = UriComponentsBuilder.fromUriString(properties.frontendUrl())
                .path("/auth/callback")
                .queryParam("accessToken", tokens.accessToken())
                .queryParam("refreshToken", tokens.refreshToken())
                .build()
                .toUriString();
        response.sendRedirect(redirect);
    }

    private String firstNonNull(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
