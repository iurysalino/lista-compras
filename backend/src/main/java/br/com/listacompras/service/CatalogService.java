package br.com.listacompras.service;

import br.com.listacompras.domain.FlyerOffer;
import br.com.listacompras.dto.CatalogDtos.*;
import br.com.listacompras.repository.FlyerOfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Predicate;

@Service
public class CatalogService {
    private final FlyerOfferRepository offers;

    public CatalogService(FlyerOfferRepository offers) {
        this.offers = offers;
    }

    @Transactional(readOnly = true)
    public CatalogResponse catalog(String search, String category, UUID supermarketId) {
        LocalDate today = LocalDate.now(ZoneId.of("America/Manaus"));
        List<FlyerOffer> active = offers.findActiveCatalog(today);
        List<MarketResponse> markets = marketSummaries(active);
        List<String> categories = active.stream()
                .map(FlyerOffer::getCategoria)
                .filter(Objects::nonNull)
                .filter(value -> !value.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        Predicate<FlyerOffer> filter = offer -> matches(offer, search, category, supermarketId);
        Map<String, List<FlyerOffer>> grouped = new LinkedHashMap<>();
        active.stream().filter(filter).forEach(offer -> grouped
                .computeIfAbsent(productKey(offer), ignored -> new ArrayList<>())
                .add(offer));

        List<ProductResponse> products = grouped.entrySet().stream()
                .map(entry -> product(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(ProductResponse::menorPreco)
                        .thenComparing(ProductResponse::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();
        return new CatalogResponse(today, markets, categories, products);
    }

    private List<MarketResponse> marketSummaries(List<FlyerOffer> active) {
        Map<UUID, List<FlyerOffer>> grouped = new LinkedHashMap<>();
        active.forEach(offer -> grouped.computeIfAbsent(offer.getSupermarket().getId(), ignored -> new ArrayList<>()).add(offer));
        return grouped.values().stream()
                .map(group -> MarketResponse.from(group.get(0).getSupermarket(), group.size()))
                .sorted(Comparator.comparing(MarketResponse::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private ProductResponse product(String key, List<FlyerOffer> groupedOffers) {
        List<OfferResponse> options = groupedOffers.stream()
                .sorted(Comparator.comparing(FlyerOffer::getPreco)
                        .thenComparing(offer -> offer.getSupermarket().getNome(), String.CASE_INSENSITIVE_ORDER))
                .map(OfferResponse::from)
                .toList();
        OfferResponse cheapest = options.get(0);
        String image = options.stream().map(OfferResponse::imagemUrl).filter(Objects::nonNull).filter(value -> !value.isBlank()).findFirst().orElse("");
        int marketCount = (int) options.stream().map(OfferResponse::supermercadoId).distinct().count();
        return new ProductResponse(key, cheapest.produto(), cheapest.marca(), cheapest.categoria(), image, cheapest.preco(), cheapest.apresentacaoQuantidade(), cheapest.apresentacaoUnidade(), marketCount, options);
    }

    private boolean matches(FlyerOffer offer, String search, String category, UUID supermarketId) {
        if (supermarketId != null && !supermarketId.equals(offer.getSupermarket().getId())) return false;
        if (category != null && !category.isBlank() && !category.equalsIgnoreCase(offer.getCategoria())) return false;
        if (search == null || search.isBlank()) return true;
        String needle = normalize(search);
        return normalize(offer.getProdutoNome() + " " + Objects.toString(offer.getMarca(), "") + " " + offer.getSupermarket().getNome()).contains(needle);
    }

    private String productKey(FlyerOffer offer) {
        String product = offer.getProdutoNormalizado() == null || offer.getProdutoNormalizado().isBlank()
                ? normalize(offer.getProdutoNome())
                : normalize(offer.getProdutoNormalizado());
        return product + "|" + normalize(offer.getMarca()) + "|"
                + offer.getQuantidade().stripTrailingZeros().toPlainString() + "|"
                + offer.getUnidadeMedida().toLowerCase();
    }

    private String normalize(String value) {
        return Normalizer.normalize(Objects.toString(value, "").toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9 ]", " ")
                .trim()
                .replaceAll("\\s+", " ");
    }
}
