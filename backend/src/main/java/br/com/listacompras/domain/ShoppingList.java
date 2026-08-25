package br.com.listacompras.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "listas_compras")
public class ShoppingList {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private User user;
    private String nome;
    private String cep;
    @Column(name = "criada_em")
    private Instant criadaEm;
    @Column(name = "atualizada_em")
    private Instant atualizadaEm;
    @OneToMany(mappedBy = "list", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShoppingItem> items = new ArrayList<>();

    protected ShoppingList() {}

    public ShoppingList(User user, String nome, String cep) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.nome = nome;
        this.cep = cep;
        this.criadaEm = Instant.now();
        this.atualizadaEm = Instant.now();
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getCep() { return cep; }
    public Instant getCriadaEm() { return criadaEm; }
    public List<ShoppingItem> getItems() { return items; }
    public void touch() { this.atualizadaEm = Instant.now(); }
    public void addItem(ShoppingItem item) { items.add(item); }
}
