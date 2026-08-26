package br.com.listacompras.service;

import br.com.listacompras.domain.Flyer;
import br.com.listacompras.domain.FlyerOffer;
import br.com.listacompras.domain.Supermarket;
import br.com.listacompras.repository.FlyerOfferRepository;
import br.com.listacompras.repository.FlyerRepository;
import br.com.listacompras.repository.SupermarketRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Service
public class FlyerImportService {
    private static final double DUPLICATE_THRESHOLD = 0.90;

    private final SupermarketRepository supermarkets;
    private final FlyerRepository flyers;
    private final FlyerOfferRepository offers;
    private final TextSimilarityService textSimilarity;

    public FlyerImportService(SupermarketRepository supermarkets, FlyerRepository flyers, FlyerOfferRepository offers, TextSimilarityService textSimilarity) {
        this.supermarkets = supermarkets;
        this.flyers = flyers;
        this.offers = offers;
        this.textSimilarity = textSimilarity;
    }

    @Transactional
    public ImportResult importBundledSample() {
        try {
            ClassPathResource resource = new ClassPathResource("imports/ofertas_extraidas_2026-08-26.csv");
            if (!resource.exists()) {
                return new ImportResult(0, 0, 0);
            }
            return importStream(resource.getInputStream());
        } catch (Exception ex) {
            throw new IllegalStateException("Nao foi possivel importar ofertas iniciais.", ex);
        }
    }

    @Transactional
    public ImportResult importMultipart(MultipartFile file) {
        try {
            return importStream(file.getInputStream());
        } catch (Exception ex) {
            throw new IllegalStateException("Nao foi possivel importar o CSV de ofertas.", ex);
        }
    }

    private ImportResult importStream(InputStream inputStream) throws Exception {
        int read = 0;
        int inserted = 0;
        int duplicates = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            Iterable<CSVRecord> records = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setTrim(true)
                    .build()
                    .parse(reader);

            for (CSVRecord record : records) {
                read++;
                Supermarket supermarket = supermarket(record);
                Flyer flyer = flyer(record, supermarket);
                LocalDate start = LocalDate.parse(record.get("data_inicio"));
                LocalDate end = LocalDate.parse(record.get("data_fim"));
                String unit = record.get("unidade_medida").toLowerCase();
                String normalizedProduct = textSimilarity.normalize(record.get("produto") + " " + record.get("marca"));

                boolean duplicate = offers.findPotentialDuplicates(supermarket, unit, start, end).stream()
                        .anyMatch(existing -> textSimilarity.similarity(existing.getProdutoNormalizado(), normalizedProduct) >= DUPLICATE_THRESHOLD);
                if (duplicate) {
                    duplicates++;
                    continue;
                }

                offers.save(new FlyerOffer(
                        flyer,
                        supermarket,
                        record.get("produto"),
                        normalizedProduct,
                        blankToNull(record.get("marca")),
                        decimal(record.get("quantidade")),
                        unit,
                        decimal(record.get("preco")),
                        blankToNull(record.get("categoria")),
                        blankToNull(record.get("cidade")),
                        blankToNull(record.get("estado")),
                        null,
                        blankToNull(record.get("fonte_imagem")),
                        start,
                        end
                ));
                inserted++;
            }
        }

        return new ImportResult(read, inserted, duplicates);
    }

    private Supermarket supermarket(CSVRecord record) {
        String normalized = textSimilarity.normalize(record.get("supermercado"));
        return supermarkets.findByNomeNormalizado(normalized)
                .orElseGet(() -> supermarkets.save(new Supermarket(
                        record.get("supermercado"),
                        normalized,
                        blankToNull(record.get("cidade")),
                        blankToNull(record.get("estado")),
                        blankToNull(record.get("loja_endereco"))
                )));
    }

    private Flyer flyer(CSVRecord record, Supermarket supermarket) {
        LocalDate start = LocalDate.parse(record.get("data_inicio"));
        LocalDate end = LocalDate.parse(record.get("data_fim"));
        String source = blankToNull(record.get("fonte_imagem"));
        return flyers.findBySupermarketAndCampanhaAndDataInicioAndDataFimAndArquivoOrigem(supermarket, record.get("campanha"), start, end, source)
                .orElseGet(() -> flyers.save(new Flyer(supermarket, record.get("campanha"), start, end, blankToNull(record.get("cidade")), blankToNull(record.get("estado")), source)));
    }

    private BigDecimal decimal(String value) {
        return new BigDecimal(value.replace(",", "."));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public record ImportResult(int read, int inserted, int duplicates) {}
}
