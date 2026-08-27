package br.com.listacompras.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "usuarios")
public class User {
    @Id
    private UUID id;
    private String nome;
    private String email;
    @Column(name = "foto_url")
    private String fotoUrl;
    @Enumerated(EnumType.STRING)
    private AuthProvider provider;
    @Column(name = "provider_id")
    private String providerId;
    @Column(name = "onboarding_concluido")
    private boolean onboardingConcluido;
    private boolean ativo = true;
    private boolean bloqueado = false;
    private String cep;
    @Column(name = "criado_em")
    private Instant criadoEm;

    protected User() {}

    public User(String nome, String email, String fotoUrl, AuthProvider provider, String providerId) {
        this.id = UUID.randomUUID();
        this.nome = nome;
        this.email = email;
        this.fotoUrl = fotoUrl;
        this.provider = provider;
        this.providerId = providerId;
        this.criadoEm = Instant.now();
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getFotoUrl() { return fotoUrl; }
    public boolean isOnboardingConcluido() { return onboardingConcluido; }
    public boolean isAtivo() { return ativo; }
    public boolean isBloqueado() { return bloqueado; }
    public String getCep() { return cep; }
    public void setOnboardingConcluido(boolean onboardingConcluido) { this.onboardingConcluido = onboardingConcluido; }
    public void setCep(String cep) { this.cep = cep; }
}
