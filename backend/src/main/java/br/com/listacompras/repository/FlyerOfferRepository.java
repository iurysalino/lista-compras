package br.com.listacompras.repository;

import br.com.listacompras.domain.FlyerOffer;
import br.com.listacompras.domain.Supermarket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface FlyerOfferRepository extends JpaRepository<FlyerOffer, UUID> {
    @Query("""
            select offer from FlyerOffer offer
            join fetch offer.supermarket
            where offer.dataInicio <= :date
              and offer.dataFim >= :date
            order by offer.preco asc, offer.produtoNome asc
            """)
    List<FlyerOffer> findActiveCatalog(@Param("date") LocalDate date);

    @Query("""
            select offer from FlyerOffer offer
            join fetch offer.supermarket
            where offer.id = :id
            """)
    java.util.Optional<FlyerOffer> findByIdWithSupermarket(@Param("id") UUID id);

    @Query("""
            select offer from FlyerOffer offer
            join fetch offer.supermarket
            where offer.supermarket = :supermarket
              and offer.unidadeMedida = :unit
              and offer.dataInicio <= :endDate
              and offer.dataFim >= :startDate
            """)
    List<FlyerOffer> findPotentialDuplicates(@Param("supermarket") Supermarket supermarket, @Param("unit") String unit, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("""
            select offer from FlyerOffer offer
            join fetch offer.supermarket
            where lower(offer.estado) = lower(:estado)
              and lower(offer.cidade) = lower(:cidade)
              and offer.dataInicio <= :date
              and offer.dataFim >= :date
            """)
    List<FlyerOffer> findValidByRegion(@Param("cidade") String cidade, @Param("estado") String estado, @Param("date") LocalDate date);
}
