package br.com.listacompras.controller;

import br.com.listacompras.repository.MediaAssetRepository;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/media")
public class MediaController {
    private final MediaAssetRepository media;

    public MediaController(MediaAssetRepository media) {
        this.media = media;
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> find(@PathVariable UUID id) {
        return media.findById(id)
                .map(asset -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(asset.getMimeType()))
                        .cacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic().immutable())
                        .body(asset.getDados()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
