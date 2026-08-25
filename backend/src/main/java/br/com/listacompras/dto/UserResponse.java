package br.com.listacompras.dto;

import br.com.listacompras.domain.User;
import java.util.UUID;

public record UserResponse(UUID id, String nome, String email, String fotoUrl, boolean onboardingConcluido, String cep) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getNome(), user.getEmail(), user.getFotoUrl(), user.isOnboardingConcluido(), user.getCep());
    }
}
