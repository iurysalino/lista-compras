package br.com.listacompras.service;

import br.com.listacompras.domain.Product;
import br.com.listacompras.repository.ProductRepository;
import br.com.listacompras.repository.RegionPriceRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Optional;

@Service
public class PriceService {
    private final ProductRepository products;
    private final RegionPriceRepository prices;

    public PriceService(ProductRepository products, RegionPriceRepository prices) {
        this.products = products;
        this.prices = prices;
    }

    public EstimatedPrice estimate(String itemName, String cep) {
        Optional<Product> product = products.findFirstByNomeNormalizadoContaining(normalize(itemName));
        if (product.isEmpty()) {
            return new EstimatedPrice(null, null, BigDecimal.ZERO);
        }
        String digits = cep == null ? "" : cep.replaceAll("\\D", "");
        String prefix = digits.length() < 3 ? "690" : digits.substring(0, 3);
        BigDecimal price = prices.findFirstByProductAndCepPrefixoOrderByAtualizadoEmDesc(product.get(), prefix)
                .map(regionPrice -> regionPrice.getPrecoMedio())
                .orElse(BigDecimal.ZERO);
        return new EstimatedPrice(product.get(), product.get().getCategoria(), price);
    }

    private String normalize(String value) {
        String noAccent = Normalizer.normalize(value.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return noAccent.trim().replaceAll("\\s+", " ");
    }

    public record EstimatedPrice(Product product, String categoria, BigDecimal price) {}
}
