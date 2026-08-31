package br.com.listacompras.dto;

import br.com.listacompras.domain.FlyerOffer;
import br.com.listacompras.domain.Supermarket;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class CatalogDtos {
    public record AddOfferRequest(@NotNull UUID offerId, @Positive BigDecimal quantidade) {}

    public record MarketResponse(UUID id, String nome, String cidade, String estado, String logoUrl, int ofertas) {
        public static MarketResponse from(Supermarket market, int offers) {
            return new MarketResponse(market.getId(), market.getNome(), market.getCidade(), market.getEstado(), market.getLogoUrl(), offers);
        }
    }

    public record OfferResponse(
            UUID id,
            UUID supermercadoId,
            String supermercado,
            String supermercadoLogoUrl,
            String produto,
            String marca,
            BigDecimal apresentacaoQuantidade,
            String apresentacaoUnidade,
            BigDecimal preco,
            String categoria,
            String imagemUrl,
            LocalDate validaDe,
            LocalDate validaAte
    ) {
        public static OfferResponse from(FlyerOffer offer) {
            return new OfferResponse(
                    offer.getId(),
                    offer.getSupermarket().getId(),
                    offer.getSupermarket().getNome(),
                    offer.getSupermarket().getLogoUrl(),
                    offer.getProdutoNome(),
                    offer.getMarca(),
                    offer.getQuantidade(),
                    offer.getUnidadeMedida(),
                    offer.getPreco(),
                    offer.getCategoria(),
                    offer.getImagemUrl(),
                    offer.getDataInicio(),
                    offer.getDataFim());
        }
    }

    public record ProductResponse(
            String chave,
            String nome,
            String marca,
            String categoria,
            String imagemUrl,
            BigDecimal menorPreco,
            BigDecimal apresentacaoQuantidade,
            String apresentacaoUnidade,
            int mercados,
            List<OfferResponse> ofertas
    ) {}

    public record CatalogResponse(
            LocalDate dataReferencia,
            List<MarketResponse> mercados,
            List<String> categorias,
            List<ProductResponse> produtos
    ) {}
}
