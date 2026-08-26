package br.com.listacompras.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "encartes")
public class Flyer {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supermercado_id")
    private Supermarket supermarket;
    private String campanha;
    @Column(name = "data_inicio")
    private LocalDate dataInicio;
    @Column(name = "data_fim")
    private LocalDate dataFim;
    private String cidade;
    private String estado;
    @Column(name = "arquivo_origem")
    private String arquivoOrigem;
    @Column(name = "criado_em")
    private Instant criadoEm;

    protected Flyer() {}

    public Flyer(Supermarket supermarket, String campanha, LocalDate dataInicio, LocalDate dataFim, String cidade, String estado, String arquivoOrigem) {
        this.id = UUID.randomUUID();
        this.supermarket = supermarket;
        this.campanha = campanha;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.cidade = cidade;
        this.estado = estado;
        this.arquivoOrigem = arquivoOrigem;
        this.criadoEm = Instant.now();
    }

    public UUID getId() { return id; }
    public Supermarket getSupermarket() { return supermarket; }
}
