package se.edugrade.productservice.productlist.application;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.persistence.ProductRepository;
import se.edugrade.productservice.product.web.ProductResource;
import se.edugrade.productservice.productimport.CsvParsingException;
import se.edugrade.productservice.productimport.ProductImportService;
import se.edugrade.productservice.productlist.domain.ProductList;
import se.edugrade.productservice.productlist.persistence.ProductListRepository;
import se.edugrade.productservice.productlist.web.ProductListDetails;
import se.edugrade.productservice.productlist.web.ProductListResource;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductListService {

    private static final int MAX_LABEL_LENGTH = 120;

    private final ProductImportService productImportService;
    private final ProductRepository productRepository;
    private final ProductListRepository productListRepository;

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public ProductListResource addList(String owner, MultipartFile file, ProductListDetails details) {
        validate(details);
        List<Product> products = readProducts(file);
        String id = UUID.randomUUID().toString();
        ensureUniqueArticles(productRepository.lockOwnerProducts(owner), id, products);
        var list = new ProductList(id, owner, details.supplier().strip(), details.category().strip());
        productListRepository.save(list);
        saveProducts(owner, id, products);
        return resource(list, products.size());
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public ProductListResource replaceListProducts(String owner, String id, MultipartFile file) {
        var existing = productRepository.lockOwnerProducts(owner);
        var list = requireList(owner, id);
        List<Product> products = readProducts(file);
        ensureUniqueArticles(existing, id, products);
        productRepository.deleteListProductsInBatch(owner, id);
        saveProducts(owner, id, products);
        return resource(list, products.size());
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void deleteList(String owner, String id) {
        productRepository.lockOwnerProducts(owner);
        var list = requireList(owner, id);
        productRepository.deleteListProductsInBatch(owner, id);
        productListRepository.delete(list);
    }

    @Transactional(readOnly = true)
    public List<ProductResource> findListProducts(String owner, String id) {
        requireList(owner, id);
        return productRepository.findAllByOwnerSubjectAndProductListId(owner, id)
                .stream().map(ProductResource::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductListResource> findLists(String owner) {
        var counts = productRepository.countRowsByList(owner).stream()
                .collect(Collectors.toMap(ProductRepository.ListCount::getListId, ProductRepository.ListCount::getRowCount));
        return productListRepository.findAllByOwnerSubjectOrderBySupplierAscIdAsc(owner).stream()
                .map(list -> resource(list, counts.getOrDefault(list.getId(), 0L)))
                .toList();
    }

    @Transactional
    public ProductListResource updateList(String owner, String id, ProductListDetails details) {
        validate(details);
        long count = productRepository.lockOwnerProducts(owner).stream()
                .filter(product -> id.equals(product.getProductListId())).count();
        var list = requireList(owner, id);
        list.update(details.supplier().strip(), details.category().strip());
        return resource(list, count);
    }

    private ProductList requireList(String owner, String id) {
        return productListRepository.findByIdAndOwnerSubject(id, owner)
                .orElseThrow(ProductListService::listNotFound);
    }

    private void saveProducts(String owner, String productListId, List<Product> products) {
        products.forEach(product -> {
            product.assignToOwner(owner);
            product.assignToProductList(productListId);
        });
        productRepository.saveAll(products);
    }

    private void ensureUniqueArticles(List<Product> ownerProducts, String listId, List<Product> products) {
        var existing = ownerProducts.stream()
                .filter(product -> !listId.equals(product.getProductListId()))
                .map(product -> product.getArticleNumber().toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());
        for (Product product : products) {
            if (existing.contains(product.getArticleNumber().toUpperCase(Locale.ROOT))) {
                throw new CsvParsingException(
                        "artikelnummer " + product.getArticleNumber() + " finns redan i en annan avtalslista", null);
            }
        }
    }

    private static ProductListResource resource(ProductList list, long count) {
        return new ProductListResource(list.getId(), list.getSupplier(), list.getCategory(), count);
    }

    private static void validate(ProductListDetails details) {
        if (invalidLabel(details.supplier()) || invalidLabel(details.category())) {
            var error = new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Leverantör och kategori måste anges och får vara högst 120 tecken.");
            error.getBody().setProperty("code", "VALIDATION_FAILED");
            throw error;
        }
    }

    private static boolean invalidLabel(String value) {
        return value == null || value.isBlank() || value.strip().length() > MAX_LABEL_LENGTH;
    }

    private static ResponseStatusException listNotFound() {
        var error = new ResponseStatusException(HttpStatus.NOT_FOUND, "Avtalslistan hittades inte.");
        error.getBody().setProperty("code", "PRODUCT_LIST_NOT_FOUND");
        return error;
    }

    private List<Product> readProducts(MultipartFile file) {
        if (file.isEmpty()) {
            throw new CsvParsingException("filen är tom", null);
        }
        try (InputStream inputStream = file.getInputStream()) {
            return productImportService.importProducts(inputStream);
        } catch (IOException e) {
            throw new CsvParsingException("filen gick inte att öppna", e);
        }
    }
}
