package br.com.listacompras.repository;

import br.com.listacompras.domain.Supermarket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface SupermarketRepository extends JpaRepository<Supermarket, UUID> {
    Optional<Supermarket> findByNomeNormalizado(String nomeNormalizado);
}
