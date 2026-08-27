package br.com.listacompras.controller;

import br.com.listacompras.dto.ListDtos.*;
import br.com.listacompras.dto.CatalogDtos.AddOfferRequest;
import br.com.listacompras.service.ShoppingListService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lists")
public class ShoppingListController {
    private final ShoppingListService service;

    public ShoppingListController(ShoppingListService service) {
        this.service = service;
    }

    @GetMapping
    public List<ListResponse> all() {
        return service.allForCurrentUser();
    }

    @PostMapping
    public ListResponse create(@Valid @RequestBody CreateListRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    public ListResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping("/{id}/items")
    public ListResponse addItem(@PathVariable UUID id, @Valid @RequestBody AddItemRequest request) {
        return service.addItem(id, request);
    }

    @PostMapping("/{id}/items/from-offer")
    public ListResponse addOffer(@PathVariable UUID id, @Valid @RequestBody AddOfferRequest request) {
        return service.addOffer(id, request);
    }

    @PatchMapping("/{id}/items/{itemId}")
    public ListResponse updateItem(@PathVariable UUID id, @PathVariable UUID itemId, @Valid @RequestBody UpdateItemRequest request) {
        return service.updateItem(id, itemId, request);
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ListResponse removeItem(@PathVariable UUID id, @PathVariable UUID itemId) {
        return service.removeItem(id, itemId);
    }

    @PostMapping("/{id}/duplicate")
    public ListResponse duplicate(@PathVariable UUID id) {
        return service.duplicate(id);
    }
}
