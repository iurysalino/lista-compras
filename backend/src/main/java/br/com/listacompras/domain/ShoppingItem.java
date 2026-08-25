package br.com.listacompras.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "itens_lista")
public class ShoppingItem {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lista_id")
    private ShoppingList list;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id")
    private Product product;
    private String nome;
    private String categoria;
    private BigDecimal quantidade;
    @Column(name = "preco_estimado")
    private BigDecimal precoEstimado;
    private boolean comprado;
    @Column(name = "criado_em")
    private Instant criadoEm;

    protected ShoppingItem() {}

    public ShoppingItem(ShoppingList list, Product product, String nome, String categoria, BigDecimal quantidade, BigDecimal precoEstimado) {
        this.id = UUID.randomUUID();
        this.list = list;
        this.product = product;
        this.nome = nome;
        this.categoria = categoria;
        this.quantidade = quantidade;
        this.precoEstimado = precoEstimado;
        this.criadoEm = Instant.now();
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public BigDecimal getQuantidade() { return quantidade; }
    public BigDecimal getPrecoEstimado() { return precoEstimado; }
    public boolean isComprado() { return comprado; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }
    public void setComprado(boolean comprado) { this.comprado = comprado; }
}
