package br.com.listacompras.dto;

import br.com.listacompras.domain.ShoppingItem;
import br.com.listacompras.domain.ShoppingList;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class ListDtos {
    public record CreateListRequest(@NotBlank String nome, String cep) {}
    public record AddItemRequest(@NotBlank String nome, String categoria, @Positive BigDecimal quantidade, String unidadeMedida) {}
    public record UpdateItemRequest(@Positive BigDecimal quantidade, String unidadeMedida, Boolean comprado) {}
    public record ItemResponse(UUID id, String nome, String categoria, BigDecimal quantidade, String unidadeMedida, BigDecimal precoEstimado, BigDecimal subtotal, String imagemUrl, String fontePreco, String mercadoMaisBarato, String opcoesPrecoJson, boolean comprado) {
        public static ItemResponse from(ShoppingItem item) {
            return new ItemResponse(
                    item.getId(),
                    item.getNome(),
                    item.getCategoria(),
                    item.getQuantidade(),
                    item.getUnidadeMedida(),
                    item.getPrecoEstimado(),
                    item.getPrecoEstimado().multiply(item.getQuantidade()),
                    item.getImagemUrl(),
                    item.getFontePreco(),
                    item.getMercadoMaisBarato(),
                    item.getOpcoesPrecoJson(),
                    item.isComprado());
        }
    }
    public record ListResponse(UUID id, String nome, String cep, Instant criadaEm, BigDecimal totalEstimado, List<ItemResponse> items) {
        public static ListResponse from(ShoppingList list) {
            List<ItemResponse> items = list.getItems().stream().map(ItemResponse::from).toList();
            BigDecimal total = items.stream().map(ItemResponse::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            return new ListResponse(list.getId(), list.getNome(), list.getCep(), list.getCriadaEm(), total, items);
        }
    }
}
