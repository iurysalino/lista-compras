package br.com.listacompras.config;

import br.com.listacompras.service.FlyerImportService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlyerImportRunner {
    @Bean
    @ConditionalOnProperty(prefix = "app", name = "import-sample-offers", havingValue = "true", matchIfMissing = true)
    CommandLineRunner importSampleOffers(FlyerImportService service) {
        return args -> service.importBundledSample();
    }
}
