package br.com.listacompras.repository;

import br.com.listacompras.domain.Flyer;
import br.com.listacompras.domain.Supermarket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface FlyerRepository extends JpaRepository<Flyer, UUID> {
    Optional<Flyer> findBySupermarketAndCampanhaAndDataInicioAndDataFimAndArquivoOrigem(Supermarket supermarket, String campanha, LocalDate dataInicio, LocalDate dataFim, String arquivoOrigem);
}
