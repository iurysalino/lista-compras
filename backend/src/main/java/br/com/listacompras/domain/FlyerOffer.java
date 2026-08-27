package br.com.listacompras.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "ofertas_encarte")
public class FlyerOffer {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encarte_id")
    private Flyer flyer;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supermercado_id")
    private Supermarket supermarket;
    @Column(name = "produto_nome")
    private String produtoNome;
    @Column(name = "produto_normalizado")
    private String produtoNormalizado;
    private String marca;
    private BigDecimal quantidade;
    @Column(name = "unidade_medida")
    private String unidadeMedida;
    private BigDecimal preco;
    private String categoria;
    private String cidade;
    private String estado;
    @Column(name = "imagem_url")
    private String imagemUrl;
    @Column(name = "arquivo_origem")
    private String arquivoOrigem;
    @Column(name = "data_inicio")
    private LocalDate dataInicio;
    @Column(name = "data_fim")
    private LocalDate dataFim;
    @Column(name = "criado_em")
    private Instant criadoEm;

    protected FlyerOffer() {}

    public FlyerOffer(Flyer flyer, Supermarket supermarket, String produtoNome, String produtoNormalizado, String marca, BigDecimal quantidade, String unidadeMedida, BigDecimal preco, String categoria, String cidade, String estado, String imagemUrl, String arquivoOrigem, LocalDate dataInicio, LocalDate dataFim) {
        this.id = UUID.randomUUID();
        this.flyer = flyer;
        this.supermarket = supermarket;
        this.produtoNome = produtoNome;
        this.produtoNormalizado = produtoNormalizado;
        this.marca = marca;
        this.quantidade = quantidade;
        this.unidadeMedida = unidadeMedida;
        this.preco = preco;
        this.categoria = categoria;
        this.cidade = cidade;
        this.estado = estado;
        this.imagemUrl = imagemUrl;
        this.arquivoOrigem = arquivoOrigem;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.criadoEm = Instant.now();
    }

    public String getProdutoNome() { return produtoNome; }
    public UUID getId() { return id; }
    public String getProdutoNormalizado() { return produtoNormalizado; }
    public String getMarca() { return marca; }
    public String getUnidadeMedida() { return unidadeMedida; }
    public BigDecimal getPreco() { return preco; }
    public BigDecimal getQuantidade() { return quantidade; }
    public String getCategoria() { return categoria; }
    public String getImagemUrl() { return imagemUrl; }
    public Supermarket getSupermarket() { return supermarket; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
}
