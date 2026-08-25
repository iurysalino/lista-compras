package br.com.listacompras.repository;

import br.com.listacompras.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findFirstByNomeNormalizadoContaining(String nomeNormalizado);
}
