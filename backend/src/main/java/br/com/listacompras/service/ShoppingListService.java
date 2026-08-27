package br.com.listacompras.service;

import br.com.listacompras.domain.ShoppingItem;
import br.com.listacompras.domain.ShoppingList;
import br.com.listacompras.domain.User;
import br.com.listacompras.dto.CatalogDtos.AddOfferRequest;
import br.com.listacompras.dto.ListDtos.*;
import br.com.listacompras.repository.FlyerOfferRepository;
import br.com.listacompras.repository.ShoppingItemRepository;
import br.com.listacompras.repository.ShoppingListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ShoppingListService {
    private final CurrentUserService currentUserService;
    private final ShoppingListRepository lists;
    private final ShoppingItemRepository items;
    private final PriceService priceService;
    private final FlyerOfferRepository offers;
    private final ObjectMapper objectMapper;

    public ShoppingListService(CurrentUserService currentUserService, ShoppingListRepository lists, ShoppingItemRepository items, PriceService priceService, FlyerOfferRepository offers, ObjectMapper objectMapper) {
        this.currentUserService = currentUserService;
        this.lists = lists;
        this.items = items;
        this.priceService = priceService;
        this.offers = offers;
        this.objectMapper = objectMapper;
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
    public ListResponse addOffer(UUID listId, AddOfferRequest request) {
        User user = currentUserService.currentUser();
        ShoppingList list = lists.findWithItemsByIdAndUserId(listId, user.getId()).orElseThrow();
        var offer = offers.findByIdWithSupermarket(request.offerId()).orElseThrow();
        LocalDate today = LocalDate.now(ZoneId.of("America/Manaus"));
        if (offer.getDataInicio().isAfter(today) || offer.getDataFim().isBefore(today)) {
            throw new IllegalArgumentException("Esta oferta nao esta mais vigente.");
        }
        BigDecimal quantity = request.quantidade() == null ? BigDecimal.ONE : request.quantidade();
        var existing = list.getItems().stream()
                .filter(item -> item.getSourceOffer() != null && item.getSourceOffer().getId().equals(offer.getId()))
                .findFirst();
        if (existing.isPresent()) {
            existing.get().addQuantidade(quantity);
        } else {
            String source = "Oferta valida ate " + offer.getDataFim();
            String options = offerOptionsJson(offer);
            list.addItem(new ShoppingItem(
                    list,
                    null,
                    offer,
                    offer.getProdutoNome(),
                    offer.getCategoria(),
                    quantity,
                    offer.getUnidadeMedida(),
                    offer.getPreco(),
                    offer.getImagemUrl(),
                    source,
                    offer.getSupermarket().getNome(),
                    options));
        }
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
        if (item.getSourceOffer() == null && request.unidadeMedida() != null && !request.unidadeMedida().isBlank()) {
            unitChanged = !request.unidadeMedida().equals(item.getUnidadeMedida());
            item.setUnidadeMedida(request.unidadeMedida());
        }
        if (request.comprado() != null) item.setComprado(request.comprado());
        if (item.getSourceOffer() == null && (unitChanged || item.getOpcoesPrecoJson() == null || item.getOpcoesPrecoJson().isBlank())) {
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
        source.getItems().forEach(item -> copy.addItem(new ShoppingItem(copy, null, item.getSourceOffer(), item.getNome(), item.getCategoria(), item.getQuantidade(), item.getUnidadeMedida(), item.getPrecoEstimado(), item.getImagemUrl(), item.getFontePreco(), item.getMercadoMaisBarato(), item.getOpcoesPrecoJson())));
        return ListResponse.from(lists.save(copy));
    }

    private void refreshLegacyItems(ShoppingList list) {
        boolean changed = false;
        for (ShoppingItem item : list.getItems()) {
            if (item.getSourceOffer() == null && (item.getOpcoesPrecoJson() == null || item.getOpcoesPrecoJson().isBlank())) {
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

    private String offerOptionsJson(br.com.listacompras.domain.FlyerOffer offer) {
        Map<String, Object> option = new LinkedHashMap<>();
        option.put("ofertaId", offer.getId());
        option.put("supermercado", offer.getSupermarket().getNome());
        option.put("produto", offer.getProdutoNome());
        option.put("preco", offer.getPreco());
        option.put("unidadeMedida", offer.getUnidadeMedida());
        option.put("validaAte", offer.getDataFim());
        try {
            return objectMapper.writeValueAsString(List.of(option));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Nao foi possivel preparar os dados da oferta.", exception);
        }
    }
}
