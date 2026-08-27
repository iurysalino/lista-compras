package br.com.listacompras.controller;

import br.com.listacompras.dto.CatalogDtos.CatalogResponse;
import br.com.listacompras.service.CatalogService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {
    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping
    public CatalogResponse catalog(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) UUID supermercadoId
    ) {
        return service.catalog(busca, categoria, supermercadoId);
    }
}
