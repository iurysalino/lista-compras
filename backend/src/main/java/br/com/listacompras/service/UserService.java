package br.com.listacompras.service;

import br.com.listacompras.domain.AuthProvider;
import br.com.listacompras.domain.User;
import br.com.listacompras.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    @Transactional
    public User upsertOAuthUser(String nome, String email, String fotoUrl, AuthProvider provider, String providerId) {
        return users.findByEmail(email).orElseGet(() -> users.save(new User(nome, email, fotoUrl, provider, providerId)));
    }

    @Transactional
    public User demoUser() {
        return users.findByEmail("demo@listacompras.local")
                .orElseGet(() -> users.save(new User("Usuario Demo", "demo@listacompras.local", null, AuthProvider.DEMO, "demo")));
    }

    @Transactional
    public User completeOnboarding(User user, boolean completed) {
        user.setOnboardingConcluido(completed);
        return users.save(user);
    }
}
