package br.com.listacompras.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "preco_regiao")
public class RegionPrice {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id")
    private Product product;
    @Column(name = "cep_prefixo")
    private String cepPrefixo;
    @Column(name = "preco_medio")
    private BigDecimal precoMedio;
    @Column(name = "atualizado_em")
    private LocalDate atualizadoEm;

    protected RegionPrice() {}

    public Product getProduct() { return product; }
    public BigDecimal getPrecoMedio() { return precoMedio; }
}
