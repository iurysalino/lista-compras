package br.com.listacompras.repository;

import br.com.listacompras.domain.Product;
import br.com.listacompras.domain.RegionPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface RegionPriceRepository extends JpaRepository<RegionPrice, UUID> {
    Optional<RegionPrice> findFirstByProductAndCepPrefixoOrderByAtualizadoEmDesc(Product product, String cepPrefixo);
}
