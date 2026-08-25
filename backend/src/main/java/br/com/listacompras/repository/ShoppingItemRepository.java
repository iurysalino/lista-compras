package br.com.listacompras.repository;

import br.com.listacompras.domain.ShoppingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ShoppingItemRepository extends JpaRepository<ShoppingItem, UUID> {
    Optional<ShoppingItem> findByIdAndListId(UUID id, UUID listId);
}
