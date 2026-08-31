package br.com.listacompras.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "supermercados")
public class Supermarket {
    @Id
    private UUID id;
    private String nome;
    @Column(name = "nome_normalizado")
    private String nomeNormalizado;
    private String cidade;
    private String estado;
    private String enderecos;
    @Column(name = "logo_url")
    private String logoUrl;
    @Column(name = "criado_em")
    private Instant criadoEm;

    protected Supermarket() {}

    public Supermarket(String nome, String nomeNormalizado, String cidade, String estado, String enderecos) {
        this.id = UUID.randomUUID();
        this.nome = nome;
        this.nomeNormalizado = nomeNormalizado;
        this.cidade = cidade;
        this.estado = estado;
        this.enderecos = enderecos;
        this.criadoEm = Instant.now();
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getNomeNormalizado() { return nomeNormalizado; }
    public String getCidade() { return cidade; }
    public String getEstado() { return estado; }
    public String getLogoUrl() { return logoUrl; }
}
