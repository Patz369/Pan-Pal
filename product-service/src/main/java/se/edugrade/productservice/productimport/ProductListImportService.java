package se.edugrade.productservice.productimport;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.persistence.ProductRepository;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductListImportService {

    private static final Logger log = LoggerFactory.getLogger(ProductListImportService.class);
    private final ProductImportService productImportService;
    private final ProductRepository productRepository;

    // MySQL låser det indexerade ägarintervallet när rader tas bort, även för en tom lista.
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public ImportResponse replaceProductList(String ownerSubject, MultipartFile file) {
        if (file.isEmpty()) {
            log.warn("Import stoppad: filen {} är tom", file.getOriginalFilename());
            throw new CsvParsingException("filen är tom", null);
        }

        // Hela filen läses och kontrolleras först. Den gamla listan tas bort bara om den nya är giltig.
        List<Product> products = readProducts(file);
        products.forEach(product -> product.assignToOwner(ownerSubject));
        productRepository.deleteAllByOwnerSubjectInBatch(ownerSubject);
        productRepository.saveAll(products);

        log.info("Avtalslistan ersattes med {} produkter från {}", products.size(), file.getOriginalFilename());
        return new ImportResponse(products.size());
    }

    private List<Product> readProducts(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            return productImportService.importProducts(inputStream);
        } catch (IOException e) {
            throw new CsvParsingException("filen gick inte att öppna", e);
        }
    }
}
