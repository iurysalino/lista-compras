package br.com.listacompras.service;

import br.com.listacompras.domain.Product;
import br.com.listacompras.domain.FlyerOffer;
import br.com.listacompras.repository.FlyerOfferRepository;
import br.com.listacompras.repository.ProductRepository;
import br.com.listacompras.repository.RegionPriceRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class PriceService {
    private final ProductRepository products;
    private final RegionPriceRepository prices;
    private final FlyerOfferRepository flyerOffers;
    private final TextSimilarityService textSimilarity;
    private final RestClient restClient;

    public PriceService(ProductRepository products, RegionPriceRepository prices, FlyerOfferRepository flyerOffers, TextSimilarityService textSimilarity) {
        this.products = products;
        this.prices = prices;
        this.flyerOffers = flyerOffers;
        this.textSimilarity = textSimilarity;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.mercadolibre.com")
                .defaultHeader("User-Agent", "ListaCompras/1.0")
                .build();
    }

    public EstimatedPrice estimate(String itemName, String cep) {
        return estimate(itemName, cep, "un");
    }

    public EstimatedPrice estimate(String itemName, String cep, String requestedUnit) {
        Optional<EstimatedPrice> flyer = estimateFromFlyers(itemName, cep, requestedUnit);
        if (flyer.isPresent()) {
            return flyer.get();
        }

        Optional<EstimatedPrice> online = estimateOnline(itemName, cep);
        if (online.isPresent()) {
            return online.get();
        }

        Optional<Product> product = products.findFirstByNomeNormalizadoContaining(normalize(itemName));
        if (product.isEmpty()) {
            return new EstimatedPrice(null, null, BigDecimal.ZERO, null, "Sem fonte");
        }
        String digits = cep == null ? "" : cep.replaceAll("\\D", "");
        String prefix = digits.length() < 3 ? "690" : digits.substring(0, 3);
        BigDecimal price = prices.findFirstByProductAndCepPrefixoOrderByAtualizadoEmDesc(product.get(), prefix)
                .map(regionPrice -> regionPrice.getPrecoMedio())
                .orElse(BigDecimal.ZERO);
        return new EstimatedPrice(product.get(), product.get().getCategoria(), price, null, "Base local");
    }

    private Optional<EstimatedPrice> estimateFromFlyers(String itemName, String cep, String requestedUnit) {
        Region region = regionFromCep(cep);
        List<FlyerOfferMatch> matches = flyerOffers.findValidByRegion(region.city(), region.state(), LocalDate.now()).stream()
                .map(offer -> new FlyerOfferMatch(offer, textSimilarity.similarity(itemName, offer.getProdutoNormalizado())))
                .filter(match -> match.score() >= 0.62)
                .sorted(Comparator.comparing(FlyerOfferMatch::score).reversed())
                .limit(8)
                .toList();

        if (matches.isEmpty()) {
            return Optional.empty();
        }

        List<BigDecimal> normalizedPrices = matches.stream()
                .map(match -> normalizePriceForUnit(match.offer(), requestedUnit))
                .filter(price -> price.compareTo(BigDecimal.ZERO) > 0)
                .toList();
        if (normalizedPrices.isEmpty()) {
            return Optional.empty();
        }

        BigDecimal average = normalizedPrices.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(normalizedPrices.size()), 2, RoundingMode.HALF_UP);
        FlyerOffer best = matches.get(0).offer();
        String source = "Encartes de supermercados (" + normalizedPrices.size() + " oferta" + (normalizedPrices.size() == 1 ? "" : "s") + ")";
        String imageUrl = best.getImagemUrl();
        if (imageUrl == null) {
            imageUrl = findOnlineImage(itemName).orElse(null);
        }
        return Optional.of(new EstimatedPrice(null, best.getCategoria(), average, imageUrl, source));
    }

    private BigDecimal normalizePriceForUnit(FlyerOffer offer, String requestedUnit) {
        String offerUnit = offer.getUnidadeMedida() == null ? "un" : offer.getUnidadeMedida().toLowerCase();
        String targetUnit = requestedUnit == null || requestedUnit.isBlank() ? offerUnit : requestedUnit.toLowerCase();
        if (offerUnit.equals(targetUnit)) {
            return offer.getPreco();
        }
        Optional<BigDecimal> offerFactor = metricFactor(offerUnit);
        Optional<BigDecimal> targetFactor = metricFactor(targetUnit);
        if (offerFactor.isPresent() && targetFactor.isPresent()) {
            BigDecimal offerBaseQuantity = offer.getQuantidade().multiply(offerFactor.get());
            if (offerBaseQuantity.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
            return offer.getPreco().divide(offerBaseQuantity, 6, RoundingMode.HALF_UP)
                    .multiply(targetFactor.get())
                    .setScale(2, RoundingMode.HALF_UP);
        }
        return offer.getPreco();
    }

    private Optional<BigDecimal> metricFactor(String unit) {
        return switch (unit) {
            case "g", "ml" -> Optional.of(BigDecimal.ONE);
            case "kg", "l" -> Optional.of(BigDecimal.valueOf(1000));
            default -> Optional.empty();
        };
    }

    private Optional<EstimatedPrice> estimateOnline(String itemName, String cep) {
        try {
            String query = itemName + " " + regionLabel(cep);
            JsonNode response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/sites/MLB/search")
                            .queryParam("q", query)
                            .queryParam("limit", 12)
                            .build())
                    .retrieve()
                    .body(JsonNode.class);
            if (response == null || !response.has("results")) {
                return Optional.empty();
            }

            List<BigDecimal> values = new ArrayList<>();
            String imageUrl = null;
            String category = null;
            for (JsonNode item : response.get("results")) {
                if (values.size() >= 8) break;
                if (!item.hasNonNull("price")) continue;
                BigDecimal price = item.get("price").decimalValue();
                if (price.compareTo(BigDecimal.ZERO) <= 0) continue;
                values.add(price);
                if (imageUrl == null && item.hasNonNull("thumbnail")) {
                    imageUrl = item.get("thumbnail").asText().replace("http://", "https://");
                }
                if (category == null && item.hasNonNull("domain_id")) {
                    category = humanizeCategory(item.get("domain_id").asText());
                }
            }

            if (values.isEmpty()) {
                return Optional.empty();
            }

            BigDecimal total = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal average = total.divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
            return Optional.of(new EstimatedPrice(null, category, average, imageUrl, "Mercado Livre Brasil"));
        } catch (RuntimeException ex) {
            return Optional.empty();
        }
    }

    private Optional<String> findOnlineImage(String itemName) {
        try {
            JsonNode response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/sites/MLB/search")
                            .queryParam("q", itemName)
                            .queryParam("limit", 1)
                            .build())
                    .retrieve()
                    .body(JsonNode.class);
            if (response != null && response.has("results") && !response.get("results").isEmpty()) {
                JsonNode first = response.get("results").get(0);
                if (first.hasNonNull("thumbnail")) {
                    return Optional.of(first.get("thumbnail").asText().replace("http://", "https://"));
                }
            }
        } catch (RuntimeException ignored) {
        }
        return Optional.empty();
    }

    private String regionLabel(String cep) {
        String digits = cep == null ? "" : cep.replaceAll("\\D", "");
        if (digits.startsWith("69")) return "Manaus Amazonas";
        if (digits.startsWith("01") || digits.startsWith("02") || digits.startsWith("03") || digits.startsWith("04") || digits.startsWith("05")) return "Sao Paulo";
        if (digits.startsWith("20") || digits.startsWith("21") || digits.startsWith("22")) return "Rio de Janeiro";
        if (digits.startsWith("30") || digits.startsWith("31")) return "Belo Horizonte";
        return "Brasil";
    }

    private Region regionFromCep(String cep) {
        String digits = cep == null ? "" : cep.replaceAll("\\D", "");
        if (digits.startsWith("69") || digits.isBlank()) {
            return new Region("Boa Vista", "RR");
        }
        return new Region("Boa Vista", "RR");
    }

    private String humanizeCategory(String domainId) {
        String cleaned = domainId.replace("MLB-", "").replace("_", " ").toLowerCase();
        return cleaned.isBlank() ? null : Character.toUpperCase(cleaned.charAt(0)) + cleaned.substring(1);
    }

    private String normalize(String value) {
        String noAccent = Normalizer.normalize(value.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return noAccent.trim().replaceAll("\\s+", " ");
    }

    public record EstimatedPrice(Product product, String categoria, BigDecimal price, String imageUrl, String source) {}
    private record Region(String city, String state) {}
    private record FlyerOfferMatch(FlyerOffer offer, double score) {}
}
