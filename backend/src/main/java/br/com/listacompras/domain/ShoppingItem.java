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
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oferta_encarte_id")
    private FlyerOffer sourceOffer;
    private String nome;
    private String categoria;
    private BigDecimal quantidade;
    @Column(name = "unidade_medida")
    private String unidadeMedida;
    @Column(name = "preco_estimado")
    private BigDecimal precoEstimado;
    @Column(name = "imagem_url")
    private String imagemUrl;
    @Column(name = "fonte_preco")
    private String fontePreco;
    @Column(name = "mercado_mais_barato")
    private String mercadoMaisBarato;
    @Column(name = "opcoes_preco_json")
    private String opcoesPrecoJson;
    private boolean comprado;
    @Column(name = "criado_em")
    private Instant criadoEm;

    protected ShoppingItem() {}

    public ShoppingItem(ShoppingList list, Product product, String nome, String categoria, BigDecimal quantidade, String unidadeMedida, BigDecimal precoEstimado, String imagemUrl, String fontePreco, String mercadoMaisBarato, String opcoesPrecoJson) {
        this(list, product, null, nome, categoria, quantidade, unidadeMedida, precoEstimado, imagemUrl, fontePreco, mercadoMaisBarato, opcoesPrecoJson);
    }

    public ShoppingItem(ShoppingList list, Product product, FlyerOffer sourceOffer, String nome, String categoria, BigDecimal quantidade, String unidadeMedida, BigDecimal precoEstimado, String imagemUrl, String fontePreco, String mercadoMaisBarato, String opcoesPrecoJson) {
        this.id = UUID.randomUUID();
        this.list = list;
        this.product = product;
        this.sourceOffer = sourceOffer;
        this.nome = nome;
        this.categoria = categoria;
        this.quantidade = quantidade;
        this.unidadeMedida = unidadeMedida;
        this.precoEstimado = precoEstimado;
        this.imagemUrl = imagemUrl;
        this.fontePreco = fontePreco;
        this.mercadoMaisBarato = mercadoMaisBarato;
        this.opcoesPrecoJson = opcoesPrecoJson;
        this.criadoEm = Instant.now();
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public BigDecimal getQuantidade() { return quantidade; }
    public String getUnidadeMedida() { return unidadeMedida; }
    public BigDecimal getPrecoEstimado() { return precoEstimado; }
    public String getImagemUrl() { return imagemUrl; }
    public String getFontePreco() { return fontePreco; }
    public String getMercadoMaisBarato() { return mercadoMaisBarato; }
    public String getOpcoesPrecoJson() { return opcoesPrecoJson; }
    public boolean isComprado() { return comprado; }
    public FlyerOffer getSourceOffer() { return sourceOffer; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }
    public void setUnidadeMedida(String unidadeMedida) { this.unidadeMedida = unidadeMedida; }
    public void setComprado(boolean comprado) { this.comprado = comprado; }
    public void addQuantidade(BigDecimal quantidade) { this.quantidade = this.quantidade.add(quantidade); }
    public void applyEstimate(String categoria, BigDecimal precoEstimado, String imagemUrl, String fontePreco, String mercadoMaisBarato, String opcoesPrecoJson) {
        this.categoria = categoria;
        this.precoEstimado = precoEstimado;
        this.imagemUrl = imagemUrl;
        this.fontePreco = fontePreco;
        this.mercadoMaisBarato = mercadoMaisBarato;
        this.opcoesPrecoJson = opcoesPrecoJson;
    }
}
