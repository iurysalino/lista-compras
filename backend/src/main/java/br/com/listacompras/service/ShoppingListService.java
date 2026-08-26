package br.com.listacompras.service;

import br.com.listacompras.domain.ShoppingItem;
import br.com.listacompras.domain.ShoppingList;
import br.com.listacompras.domain.User;
import br.com.listacompras.dto.ListDtos.*;
import br.com.listacompras.repository.ShoppingItemRepository;
import br.com.listacompras.repository.ShoppingListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class ShoppingListService {
    private final CurrentUserService currentUserService;
    private final ShoppingListRepository lists;
    private final ShoppingItemRepository items;
    private final PriceService priceService;

    public ShoppingListService(CurrentUserService currentUserService, ShoppingListRepository lists, ShoppingItemRepository items, PriceService priceService) {
        this.currentUserService = currentUserService;
        this.lists = lists;
        this.items = items;
        this.priceService = priceService;
    }

    @Transactional
    public List<ListResponse> allForCurrentUser() {
        User user = currentUserService.currentUser();
        return lists.findByUserIdOrderByCriadaEmDesc(user.getId()).stream()
                .peek(this::refreshLegacyItems)
                .map(ListResponse::from)
                .toList();
    }

    @Transactional
    public ListResponse create(CreateListRequest request) {
        User user = currentUserService.currentUser();
        if (request.cep() != null) {
            user.setCep(request.cep());
        }
        return ListResponse.from(lists.save(new ShoppingList(user, request.nome(), request.cep() == null ? user.getCep() : request.cep())));
    }

    @Transactional
    public ListResponse get(UUID id) {
        User user = currentUserService.currentUser();
        ShoppingList list = lists.findWithItemsByIdAndUserId(id, user.getId()).orElseThrow();
        refreshLegacyItems(list);
        return ListResponse.from(list);
    }

    @Transactional
    public ListResponse addItem(UUID listId, AddItemRequest request) {
        User user = currentUserService.currentUser();
        ShoppingList list = lists.findWithItemsByIdAndUserId(listId, user.getId()).orElseThrow();
        BigDecimal quantity = request.quantidade() == null ? BigDecimal.ONE : request.quantidade();
        String unit = request.unidadeMedida() == null || request.unidadeMedida().isBlank() ? "un" : request.unidadeMedida();
        var estimate = priceService.estimate(request.nome(), list.getCep(), unit);
        String category = request.categoria() == null ? estimate.categoria() : request.categoria();
        list.addItem(new ShoppingItem(list, estimate.product(), request.nome(), category, quantity, unit, estimate.price(), estimate.imageUrl(), estimate.source(), estimate.cheapestMarket(), estimate.offerOptionsJson()));
        list.touch();
        return ListResponse.from(lists.save(list));
    }

    @Transactional
    public ListResponse updateItem(UUID listId, UUID itemId, UpdateItemRequest request) {
        User user = currentUserService.currentUser();
        ShoppingList list = lists.findWithItemsByIdAndUserId(listId, user.getId()).orElseThrow();
        ShoppingItem item = items.findByIdAndListId(itemId, list.getId()).orElseThrow();
        if (request.quantidade() != null) item.setQuantidade(request.quantidade());
        boolean unitChanged = false;
        if (request.unidadeMedida() != null && !request.unidadeMedida().isBlank()) {
            unitChanged = !request.unidadeMedida().equals(item.getUnidadeMedida());
            item.setUnidadeMedida(request.unidadeMedida());
        }
        if (request.comprado() != null) item.setComprado(request.comprado());
        if (unitChanged || item.getOpcoesPrecoJson() == null || item.getOpcoesPrecoJson().isBlank()) {
            applyEstimate(item, list.getCep());
        }
        list.touch();
        return ListResponse.from(list);
    }

    @Transactional
    public ListResponse removeItem(UUID listId, UUID itemId) {
        User user = currentUserService.currentUser();
        ShoppingList list = lists.findWithItemsByIdAndUserId(listId, user.getId()).orElseThrow();
        ShoppingItem item = items.findByIdAndListId(itemId, list.getId()).orElseThrow();
        list.getItems().removeIf(existing -> existing.getId().equals(item.getId()));
        items.delete(item);
        list.touch();
        return ListResponse.from(list);
    }

    @Transactional
    public ListResponse duplicate(UUID listId) {
        User user = currentUserService.currentUser();
        ShoppingList source = lists.findWithItemsByIdAndUserId(listId, user.getId()).orElseThrow();
        ShoppingList copy = new ShoppingList(user, source.getNome() + " copia", source.getCep());
        source.getItems().forEach(item -> copy.addItem(new ShoppingItem(copy, null, item.getNome(), item.getCategoria(), item.getQuantidade(), item.getUnidadeMedida(), item.getPrecoEstimado(), item.getImagemUrl(), item.getFontePreco(), item.getMercadoMaisBarato(), item.getOpcoesPrecoJson())));
        return ListResponse.from(lists.save(copy));
    }

    private void refreshLegacyItems(ShoppingList list) {
        boolean changed = false;
        for (ShoppingItem item : list.getItems()) {
            if (item.getOpcoesPrecoJson() == null || item.getOpcoesPrecoJson().isBlank()) {
                applyEstimate(item, list.getCep());
                changed = true;
            }
        }
        if (changed) {
            list.touch();
        }
    }

    private void applyEstimate(ShoppingItem item, String cep) {
        var estimate = priceService.estimate(item.getNome(), cep, item.getUnidadeMedida());
        String category = estimate.categoria() == null ? item.getCategoria() : estimate.categoria();
        item.applyEstimate(category, estimate.price(), estimate.imageUrl(), estimate.source(), estimate.cheapestMarket(), estimate.offerOptionsJson());
    }
}
