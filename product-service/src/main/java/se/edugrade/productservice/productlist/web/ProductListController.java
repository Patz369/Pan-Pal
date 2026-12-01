package se.edugrade.productservice.productlist.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import se.edugrade.productservice.product.web.ProductResource;
import se.edugrade.productservice.productlist.application.ProductListService;

import java.util.List;

@RestController
@RequestMapping("/api/product-lists")
@RequiredArgsConstructor
class ProductListController {
    private final ProductListService service;

    @GetMapping
    List<ProductListResource> list(@AuthenticationPrincipal(expression = "subject") String owner) {
        return service.findLists(owner);
    }

    @GetMapping("/{id}/products")
    List<ProductResource> products(@AuthenticationPrincipal(expression = "subject") String owner, @PathVariable String id) {
        return service.findListProducts(owner, id);
    }

    @PutMapping(path = "/{id}/products", consumes = "multipart/form-data")
    ProductListResource replaceProducts(
            @AuthenticationPrincipal(expression = "subject") String owner,
            @PathVariable String id,
            @RequestParam("file") MultipartFile file) {
        return service.replaceListProducts(owner, id, file);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ProductListResource create(
            @AuthenticationPrincipal(expression = "subject") String owner,
            @RequestParam("file") MultipartFile file,
            @RequestParam(name = "supplier", required = false) String supplier,
            @RequestParam(name = "category", required = false) String category) {
        return service.addList(owner, file, new ProductListDetails(supplier, category));
    }

    @PutMapping("/{id}")
    ProductListResource update(
            @AuthenticationPrincipal(expression = "subject") String owner,
            @PathVariable String id,
            @RequestBody ProductListDetails details) {
        return service.updateList(owner, id, details);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@AuthenticationPrincipal(expression = "subject") String owner, @PathVariable String id) {
        service.deleteList(owner, id);
    }
}
