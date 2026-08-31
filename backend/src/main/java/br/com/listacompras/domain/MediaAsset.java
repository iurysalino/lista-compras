package br.com.listacompras.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "media_assets")
public class MediaAsset {
    @Id
    private UUID id;
    private String tipo;
    @Column(name = "mime_type")
    private String mimeType;
    @Column(name = "dados", nullable = false)
    private byte[] dados;
    @Column(name = "criado_em")
    private Instant criadoEm;

    protected MediaAsset() {}

    public UUID getId() { return id; }
    public String getMimeType() { return mimeType; }
    public byte[] getDados() { return dados; }
}
