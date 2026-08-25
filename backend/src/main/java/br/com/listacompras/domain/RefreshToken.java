package br.com.listacompras.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private User user;
    @Column(name = "token_hash")
    private String tokenHash;
    @Column(name = "expira_em")
    private Instant expiraEm;
    private boolean revogado;
    @Column(name = "criado_em")
    private Instant criadoEm;

    protected RefreshToken() {}

    public RefreshToken(User user, String tokenHash, Instant expiraEm) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiraEm = expiraEm;
        this.criadoEm = Instant.now();
    }

    public User getUser() { return user; }
    public Instant getExpiraEm() { return expiraEm; }
    public boolean isRevogado() { return revogado; }
}
