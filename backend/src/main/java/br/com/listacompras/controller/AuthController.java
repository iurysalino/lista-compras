package br.com.listacompras.controller;

import br.com.listacompras.dto.AuthDtos.RefreshRequest;
import br.com.listacompras.dto.AuthDtos.TokenResponse;
import br.com.listacompras.dto.UserResponse;
import br.com.listacompras.service.CurrentUserService;
import br.com.listacompras.service.TokenService;
import br.com.listacompras.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final CurrentUserService currentUserService;
    private final UserService userService;
    private final TokenService tokenService;

    public AuthController(CurrentUserService currentUserService, UserService userService, TokenService tokenService) {
        this.currentUserService = currentUserService;
        this.userService = userService;
        this.tokenService = tokenService;
    }

    @GetMapping("/me")
    public UserResponse me() {
        return UserResponse.from(currentUserService.currentUser());
    }

    @PatchMapping("/me/onboarding")
    public UserResponse completeOnboarding(@RequestParam(defaultValue = "true") boolean completed) {
        var user = currentUserService.currentUser();
        return UserResponse.from(userService.completeOnboarding(user, completed));
    }

    @PostMapping("/auth/refresh")
    public TokenResponse refresh(@RequestBody RefreshRequest request) {
        return tokenService.refresh(request.refreshToken());
    }

    @PostMapping("/auth/dev-login")
    public TokenResponse devLogin() {
        return tokenService.issue(userService.demoUser());
    }
}
