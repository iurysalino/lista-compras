package br.com.listacompras.controller;

import br.com.listacompras.service.FlyerImportService;
import br.com.listacompras.service.FlyerImportService.ImportResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/offers")
public class FlyerImportController {
    private final FlyerImportService flyerImportService;

    public FlyerImportController(FlyerImportService flyerImportService) {
        this.flyerImportService = flyerImportService;
    }

    @PostMapping("/import")
    public ImportResult importCsv(@RequestParam("file") MultipartFile file) {
        return flyerImportService.importMultipart(file);
    }
}
