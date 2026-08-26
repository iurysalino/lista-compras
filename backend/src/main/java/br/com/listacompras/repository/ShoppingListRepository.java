package br.com.listacompras.repository;

import br.com.listacompras.domain.ShoppingList;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, UUID> {
    @EntityGraph(attributePaths = "items")
    List<ShoppingList> findByUserIdOrderByCriadaEmDesc(UUID userId);

    @EntityGraph(attributePaths = "items")
    Optional<ShoppingList> findWithItemsByIdAndUserId(UUID id, UUID userId);
}
