package br.com.listacompras.dto;

public class AuthDtos {
    public record TokenResponse(String accessToken, String refreshToken, UserResponse user) {}
    public record RefreshRequest(String refreshToken) {}
}
