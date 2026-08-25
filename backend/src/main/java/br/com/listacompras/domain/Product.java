package br.com.listacompras.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "produtos")
public class Product {
    @Id
    private UUID id;
    private String nome;
    @Column(name = "nome_normalizado")
    private String nomeNormalizado;
    private String categoria;

    protected Product() {}

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getNomeNormalizado() { return nomeNormalizado; }
    public String getCategoria() { return categoria; }
}
